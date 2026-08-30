package com.oj_system.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.oj_system.common.Util.MessageQueueUtil;
import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.exception.model.BizException;
import com.oj_system.mapper.ContestMapper;
import com.oj_system.mapper.ContestSubmissionMapper;
import com.oj_system.mapper.JudgeMapper;
import com.oj_system.mapper.ProblemMapper;
import com.oj_system.mapper.UserMapper;
import com.oj_system.pojo.dto.*;
import com.oj_system.pojo.entity.*;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.vo.SubmissionInfoVO;
import com.oj_system.pojo.vo.SubmissionPageVO;
import com.oj_system.pojo.vo.TestCaseResultVO;
import com.oj_system.pojo.vo.TestSampleResultVO;
import com.oj_system.service.ContestService;
import com.oj_system.service.JudgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import com.oj_system.common.constant.PermissionConstants;
import static com.oj_system.pojo.enums.JudgeStatus.PENDING;

@Service
public class JudgeServiceImpl implements JudgeService {

    @Autowired
    private JudgeMapper judgeMapper;

    @Autowired
    private ProblemMapper problemMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ContestMapper contestMapper;

    @Autowired
    private ContestSubmissionMapper contestSubmissionMapper;

    @Autowired
    private ContestService contestService;

    @Autowired
    private MessageQueueUtil messageQueueUtil;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${judger.service.url:http://localhost:8081}")
    private String judgerUrl;

    /**
     * 提交代码
     * @param judgeDTO
     * @return
     */
    public Long submitCode(JudgeDTO judgeDTO) {
        // 1. 校验题目是否存在
        Problem problem = problemMapper.getById(judgeDTO.getPid());
        if (problem == null) {
            throw new BizException("题目不存在");
        }

        // 2. 记录任务状态, pending、judging、finished ( 、判题中、判题完成)
        // (生成submission存入数据库)
        Long userId = ThreadLocalUtil.getCurrentId();

        Submission submission = Submission.builder()
                .userId(userId)
                .pid(judgeDTO.getPid())
                .contestId(judgeDTO.getContestId() != null ? judgeDTO.getContestId().intValue() : 0)
                .code(judgeDTO.getCode())
                .language(judgeDTO.getLanguage())
                .status(PENDING.getName())
                .build();
        judgeMapper.insertSubmission(submission);

        // 如果是比赛提交，校验比赛状态并插入 contest_submission
        if (judgeDTO.getContestId() != null && judgeDTO.getContestId() > 0) {
            Contest contest = contestMapper.getContestById(judgeDTO.getContestId());
            if (contest == null) {
                throw new BizException("比赛不存在");
            }
            
            // 检查是否已报名
            if (!contestMapper.isUserRegistered(judgeDTO.getContestId(), userId)) {
                throw new BizException("请先报名比赛");
            }

            // 检查比赛是否已开始
            if (contest.getStartTime() != null && contest.getStartTime().isAfter(Instant.now())) {
                throw new BizException("比赛尚未开始");
            }

            // 检查比赛是否已结束
            if (contest.getEndTime() != null && contest.getEndTime().isBefore(Instant.now())) {
                throw new BizException("比赛已结束");
            }

            // 首次提交时记录用户开始时间
            contestService.ensureUserStartTime(judgeDTO.getContestId(), userId);

            // 检查用户个人比赛时间是否已耗尽
            if (contestService.isUserTimeExpired(judgeDTO.getContestId(), userId)) {
                throw new BizException("比赛时间已耗尽");
            }
            //
            String displayId = contestMapper.getDisplayId(judgeDTO.getContestId(), judgeDTO.getPid());

            // 查找该用户在此比赛该题的已有记录，避免重复插入导致 attempts 被重置
            ContestSubmission existing = contestSubmissionMapper.getByContestUserProblem(
                    judgeDTO.getContestId(), userId, judgeDTO.getPid());
            if (existing != null) {
                existing.setSubmissionId(submission.getId());
                existing.setStatus(PENDING.getName());
                existing.setSubmitTime(new Timestamp(System.currentTimeMillis()));
                contestSubmissionMapper.update(existing);
            } else {
                ContestSubmission cs = ContestSubmission.builder()
                        // 比赛id
                        .contestId(judgeDTO.getContestId())
                        // 用户id
                        .userId(userId)
                        // 题目id
                        .pid(judgeDTO.getPid())
                        // 显示id
                        .displayId(displayId)
                        // 提交id
                        .submissionId(submission.getId())
                        // 状态
                        .status(PENDING.getName())
                        // 是否通过
                        .isAccepted(false)
                        // 尝试次数
                        .attempts(0)
                        // 首次通过时间
                        .penalty(0)
                        // 提交时间
                        .submitTime(new Timestamp(System.currentTimeMillis()))
                        .build();
                contestSubmissionMapper.insert(cs);
            }
        }

        // 3. 生成提交id ( 将submission的主键作为任务id )
        Long taskId = submission.getId();

        List<TestCase> testCases = problemMapper.getTestCases(problem.getId());

        // 生成判题任务
        JudgeTask judgeTask = JudgeTask.builder()
                .taskId(taskId)
                .pid(judgeDTO.getPid())
                .userId(userId)
                .language(judgeDTO.getLanguage())
                .code(judgeDTO.getCode())
                .timeLimit(problem.getTimeLimit())
                .memoryLimit(problem.getMemoryLimit())
                .submissionTime(submission.getSubmitTime())
                .testCases(testCases)
                .fullJudge(true)
//                .judgeType("ACM")
                .retryCount(0)
                .build();
        messageQueueUtil.sendJudgeTask(judgeTask);
        return taskId;
    }

    /**
     * 分页条件查询提交记录列表
     * @param submissionQueryDTO
     * @return
     */
    public PageResult<SubmissionPageVO> getSubmissionsByPage(SubmissionQueryDTO submissionQueryDTO) {
        Long userId = ThreadLocalUtil.getCurrentId();

        // 检查是否有查看全部提交的权限
        boolean canSeeAll = SecurityContextHolder
                .getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> PermissionConstants.SUBMISSION_LIST_ALL.equals(a.getAuthority()));

        // 无权限则只能看到自己的提交
        if (!canSeeAll) {
            submissionQueryDTO.setUserId(userId);
        }
        //PageHelper.startPage会对接下来的唯一一次查询进行包装，返回一个包装过的List
        PageHelper.startPage(submissionQueryDTO.getCurrentPage(), submissionQueryDTO.getLimit());
        Page<SubmissionPageVO> res = judgeMapper.getSubmissionsByPage(submissionQueryDTO);
        return new PageResult<>(res.getTotal(), res.getResult());
    }

    public void updateSubmission(JudgeResult judgeResult) {
        Submission submission = new Submission();
        submission.setId(judgeResult.getTaskId());
        submission.setStatus(judgeResult.getStatus());
        submission.setErrorMessage(judgeResult.getErrorMessage());
        submission.setTimeUsed(judgeResult.getTimeUsed().intValue());  // Long → Integer
        submission.setMemoryUsed(judgeResult.getMemoryUsed().intValue()); // Long → Integer
        judgeMapper.updateSubmission(submission);
    }

    public SubmissionInfoVO getSubmissionInfo(Long submitId) {
        SubmissionInfoVO submissionInfoVO = judgeMapper.getSubmissionInfoById(submitId);

        return submissionInfoVO;
    }

    /**
     * 测试示例用例
     */
    public TestSampleResultVO testSample(TestSampleDTO testSampleDTO) {
        Long userId = ThreadLocalUtil.getCurrentId();

        // 1. 查询题目信息
        Problem problem = problemMapper.getById(testSampleDTO.getPid());
        if (problem == null) {
            throw new BizException("题目不存在");
        }

        // 2. 仅获取示例测试用例(is_sample=1)
        List<TestCase> sampleTestCases = problemMapper.getSampleTestCases(problem.getId());
        if (sampleTestCases.isEmpty()) {
            throw new BizException("该题目暂无示例测试用例");
        }

        // 3. 构建判题任务(标记为非全量评测)
        JudgeTask judgeTask = JudgeTask.builder()
                .taskId(0L) // 测试示例无需taskId
                .pid(testSampleDTO.getPid())
                .userId(userId)
                .language(testSampleDTO.getLanguage())
                .code(testSampleDTO.getCode())
                .timeLimit(problem.getTimeLimit())
                .memoryLimit(problem.getMemoryLimit())
                .submissionTime(new Timestamp(System.currentTimeMillis()))
                .testCases(sampleTestCases)
                .fullJudge(false) // 关键:非全量评测,遇到错误立即终止
                .retryCount(0)
                .build();

        // 4. 同步HTTP调用judger服务
        String url = judgerUrl + "/api/judge";
        JudgerResponse response = restTemplate.postForObject(url, judgeTask, JudgerResponse.class);

        if (response == null || response.getCode() != 1) {
            throw new BizException(response != null ? response.getMsg() : "判题服务无响应");
        }

        // 5. 解包获取真实的判题结果
        JudgerResultData judgerResult = response.getData();
        if (judgerResult == null) {
            throw new BizException("判题结果为空");
        }

        // 6. 转换为VO返回
        return convertToTestSampleResultVO(judgerResult);
    }

    /**
     * 转换Judger结果为TestSampleResultVO
     */
    private TestSampleResultVO convertToTestSampleResultVO(JudgerResultData judgerResult) {
        List<TestCaseResultVO> testCaseResults = null;
        if (judgerResult.getTestCaseResults() != null) {
            testCaseResults = new ArrayList<>();
            int index = 1;
            for (JudgerCaseResult result : judgerResult.getTestCaseResults()) {
                TestCaseResultVO vo = new TestCaseResultVO();
                vo.setIndex(index++);
                vo.setTimeUsed(result.getTimeUsed());
                vo.setMemoryUsed(result.getMemoryUsed());
                vo.setStatus(result.getStatus());
                vo.setErrorMessage(result.getErrorMessage());
                testCaseResults.add(vo);
            }
        }

        return TestSampleResultVO.builder()
                .status(judgerResult.getStatus())
                .testCaseResults(testCaseResults)
                .errorMessage(judgerResult.getErrorMessage())
                .timeUsed(judgerResult.getTimeUsed())
                .memoryUsed(judgerResult.getMemoryUsed())
                .build();
    }

    /**
     * 更新比赛提交记录
     */
    public void updateContestSubmission(JudgeResult judgeResult) {
        // 先更新 submission 表
        updateSubmission(judgeResult);

        // 查询 submission 获取 contestId
        Submission submission = judgeMapper.getSubmissionById(judgeResult.getTaskId());

        if (submission == null || submission.getContestId() == null || submission.getContestId() == 0) {
            return; // 非比赛提交，跳过
        }
        
        // 查询该用户该题的 contest_submission
        ContestSubmission cs = contestSubmissionMapper.getByContestUserProblem(
                submission.getContestId().longValue(), 
                submission.getUserId(), 
                submission.getPid()
        );
        
        if (cs == null) return;
        
        // 更新状态
        cs.setStatus(judgeResult.getStatus());
        cs.setAttempts(cs.getAttempts() + 1);
        
        // 如果首次AC
        if ("ACCEPTED".equals(judgeResult.getStatus()) && !cs.getIsAccepted()) {
            cs.setIsAccepted(true);
            cs.setFirstAcTime(new Timestamp(System.currentTimeMillis()));
        }
        
        contestSubmissionMapper.update(cs);
    }

}
