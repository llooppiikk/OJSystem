package com.oj_system.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.common.constant.PermissionConstants;
import com.oj_system.exception.model.BizException;
import com.oj_system.mapper.ContestMapper;
import com.oj_system.mapper.ProblemMapper;
import com.oj_system.mapper.UserMapper;
import com.oj_system.pojo.dto.ContestDTO;
import com.oj_system.pojo.entity.Contest;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.User;
import com.oj_system.pojo.enums.ContestStatus;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.vo.ContestPageVO;
import com.oj_system.pojo.vo.ContestProblemVO;
import com.oj_system.pojo.vo.ContestRankingVO;
import com.oj_system.pojo.vo.ContestVO;
import com.oj_system.pojo.vo.ProblemStatusVO;
import com.oj_system.service.ContestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;


/**
 * @author zazhi
 * @date 2025/2/10
 * @description: 管理员比赛相关接口
 */
@Slf4j
@Service
public class ContestServiceImpl implements ContestService {

    @Autowired
    ContestMapper contestMapper;

    @Autowired
    UserMapper userMapper;

    @Autowired
    ProblemMapper problemMapper;

    /**
     * 添加比赛
     * @param contestDTO 比赛信息
     */
    public Contest createContest(ContestDTO contestDTO) {
        // 参数校验
        if (contestDTO.getTitle() == null || contestDTO.getTitle().trim().isEmpty()) {
            throw new BizException("比赛标题不能为空");
        }
        if (contestDTO.getStartTime() == null) {
            throw new BizException("开始时间不能为空");
        }
        if (contestDTO.getDuration() == null || contestDTO.getDuration() <= 0) {
            throw new BizException("比赛时长必须大于0");
        }
        
        Contest contest = new Contest();
        try {
            BeanUtils.copyProperties(contestDTO, contest);
            contest.setStatus(ContestStatus.UPCOMING.getCode()); // 默认未开始
            Long userId = ThreadLocalUtil.getCurrentId();
            contest.setCreateUser(userId); // 创建人
            contestMapper.insert(contest);
            log.info("比赛创建成功: title={}", contestDTO.getTitle());
        } catch (Exception e) {
            log.error("创建比赛失败", e);
            throw new BizException("创建比赛失败");
        }
        return contest;
    }

    /**
     * 获取当前用户创建的比赛列表
     * @return 比赛列表
     */
    public List<Contest> getContestList() {
        Long userId = ThreadLocalUtil.getCurrentId();
        List<Contest> contests = contestMapper.getContestList(userId);
        for (Contest c : contests) {
            c.setStatus(computeContestStatus(c.getStartTime(), c.getEndTime()));
        }
        return contests;
    }

    /**
     * 修改比赛
     * @param contestDTO 比赛信息
     */
    public void updateContest(ContestDTO contestDTO) {
        // 验证比赛是否存在
        Contest existingContest = contestMapper.getContestById(contestDTO.getId());
        if (existingContest == null) {
            throw new BizException("比赛不存在");
        }
        
        try {
            Contest contest = new Contest();
            BeanUtils.copyProperties(contestDTO, contest);
            contestMapper.updateContest(contest);
            log.info("比赛更新成功: id={}", contestDTO.getId());
        } catch (Exception e) {
            log.error("更新比赛失败", e);
            throw new BizException("更新比赛失败");
        }
    }

    /**
     * 删除比赛
     * @param id 比赛id
     */
    public void deleteContest(Long id) {
        // 验证比赛是否存在
        Contest existingContest = contestMapper.getContestById(id);
        if (existingContest == null) {
            throw new BizException("比赛不存在");
        }
        
        contestMapper.deleteContest(id);
        log.info("比赛删除成功: id={}", id);
    }

    /**
     * 获取比赛详细信息
     * @param ContestId 比赛id
     * @return 比赛详细信息
     */
    public ContestVO getContestDetail(Long ContestId) {
        Contest contest = contestMapper.getContestById(ContestId);
        if (contest == null) {
            throw new BizException("比赛不存在");
        }
        ContestVO contestVO = new ContestVO();
        BeanUtils.copyProperties(contest, contestVO);
        // 用SQL动态计算比赛状态，避免Java/MySQL时区差异
        contestVO.setStatus(contestMapper.getContestStatusById(ContestId));
        // 设置创建人名称
        User user = userMapper.findById(contest.getCreateUser());
        contestVO.setCreateUserName(user.getUsername());
        // 设置报名人数
        int count = contestMapper.getRegisterCount(ContestId);
        contestVO.setRegisterCount(count);
        // 设置当前用户的剩余比赛时间
        try {
            Long userId = ThreadLocalUtil.getCurrentId();
            if (userId != null) {
                long remaining = getUserRemainingSeconds(ContestId, userId);
                contestVO.setRemainingSeconds(remaining >= 0 ? remaining : null);
            }
        } catch (Exception ignored) {
            // 未登录用户跳过
        }
        return contestVO;
    }

    /**
     * 获取所有比赛
     * @return
     */
    public List<Contest> getAllContests() {
        List<Contest> contests = contestMapper.getAllContests();
        for (Contest c : contests) {
            c.setStatus(computeContestStatus(c.getStartTime(), c.getEndTime()));
        }
        return contests;
    }

    /**
     * 更新比赛状态
     * @param id 比赛id
     * @param status 比赛状态
     */
    public void updateContestStatus(Long id, Integer status) {
        // 验证比赛是否存在
        Contest existingContest = contestMapper.getContestById(id);
        if (existingContest == null) {
            throw new BizException("比赛不存在");
        }
        
        contestMapper.updateContestStatus(id, status);
        log.info("比赛状态更新成功: id={}, status={}", id, status);
    }

    /**
     * 报名比赛
     * @param contestId
     */
    public void registerContest(Long contestId) {
        Contest contest = contestMapper.getContestById(contestId);
        if(contest == null){
            throw new BizException("比赛不存在");
        }
        Long userId = ThreadLocalUtil.getCurrentId();
        if (contestMapper.isUserRegistered(contestId, userId)) {
            throw new BizException("已报名，请勿重复报名");
        }
        contestMapper.registerContest(contestId, userId);
    }

    /**
     * 添加题目到比赛
     * @param contestId 比赛id
     * @param pid 题目id
     * @param displayId
     */
    public void addProblemToContest(Long contestId, Long pid, String displayId) {
        Contest contest = contestMapper.getContestById(contestId);
        if(contest == null){
            throw new BizException("比赛不存在");
        }
        Problem problem = problemMapper.getById(pid);// 判断题目是否存在
        if(problem == null){
            throw new BizException("题目不存在");
        }
        // 比赛已经开始或结束，不能添加题目
        if(contest.getStartTime().isBefore(Instant.now())){
            throw new BizException("比赛已经开始或结束，不能添加题目");
        }
        contestMapper.addProblemToContest(contestId, pid, displayId);
    }

    /**
     * 获取比赛中的题目
     * @param contestId
     * @return
     */
    public List<ContestProblemVO> getContestProblems(Long contestId) {
        Contest contest = contestMapper.getContestById(contestId);
        if(contest == null){
            throw new BizException("比赛不存在");
        }
        // 有修改权限的用户可随时查看题目（编辑比赛时用），不触发个人计时
        Long userId = ThreadLocalUtil.getCurrentId();
        boolean canManageContest = SecurityContextHolder
                .getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> PermissionConstants.CONTEST_UPDATE.equals(a.getAuthority()));
        if (!canManageContest && contest.getStartTime().isAfter(Instant.now())) {
            throw new BizException("比赛未开始，不能查看题目");
        }
        if (!canManageContest) {
            ensureUserStartTime(contestId, userId);
        }
        return contestMapper.getContestProblems(contestId);
    }

    /**
     * 获取比赛中和未开始的比赛
     * @return
     */
    public List<Contest> getActiveOrUpcomingContests() {
        return contestMapper.getActiveOrUpcomingContests();
    }

    /**
     * 获取公开比赛列表
     * @param pageNum
     * @param pageSize
     * @param keyword
     * @param contestStatus
     * @param type
     * @return
     */
    @Override
    public PageResult<ContestPageVO> page(Integer pageNum, Integer pageSize, String keyword, Integer contestStatus, Integer type) {
        PageHelper.startPage(pageNum, pageSize);
        Page<ContestPageVO> res = contestMapper.page(keyword, contestStatus, type);
        return new PageResult<>(res.getTotal(), res.getResult());
    }

    /**
     * 获取比赛排行榜
     */
    public List<ContestRankingVO> getRanking(Long contestId) {
        // 验证比赛是否存在
        Contest contest = contestMapper.getContestById(contestId);
        if (contest == null) {
            throw new BizException("比赛不存在");
        }

        // 获取排行榜数据
        List<ContestRankingVO> rankingList = contestMapper.getContestRankingData(contestId);
        if (rankingList == null) {
            rankingList = new ArrayList<>();
        }

        // 设置排名
        int rank = 1;
        for (ContestRankingVO vo : rankingList) {
            vo.setRank(rank++);
            vo.setProblemDetails(new ArrayList<>());
        }

        return rankingList;
    }

    /**
     * 根据时间动态计算比赛状态
     */
    private int computeContestStatus(Instant startTime, Instant endTime) {
        Instant now = Instant.now();
        if (startTime.isAfter(now)) {
            return ContestStatus.UPCOMING.getCode();
        }
        if (endTime.isBefore(now)) {
            return ContestStatus.ENDED.getCode();
        }
        return ContestStatus.ACTIVE.getCode();
    }

    /**
     * 从比赛中移除题目
     */
    @Override
    public void removeProblemFromContest(Long contestId, Integer pid) {
        contestMapper.removeProblemFromContest(contestId, pid);
        log.info("从比赛移除题目: contestId={}, pid={}", contestId, pid);
    }

    /**
     * 分页查询当前用户创建的比赛
     */
    @Override
    public PageResult<ContestPageVO> pageMyContests(Integer pageNum, Integer pageSize, Long userId, String keyword) {
        // 管理员可看到全部比赛，教师只能看到自己创建的
        var authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> PermissionConstants.PROBLEM_LIST_ALL.equals(a.getAuthority()));
        PageHelper.startPage(pageNum, pageSize);
        Page<ContestPageVO> res = contestMapper.pageMyContests(isAdmin ? null : userId, keyword);
        return new PageResult<>(res.getTotal(), res.getResult());
    }

    /**
     * 记录用户比赛开始时间（仅在首次时设置）
     */
    @Override
    public void ensureUserStartTime(Long contestId, Long userId) {
        contestMapper.setUserStartTime(contestId, userId);
    }

    /**
     * 获取用户在比赛中的剩余时间（秒）
     * @return 剩余秒数，-1表示未参赛，0表示时间已耗尽
     */
    @Override
    public long getUserRemainingSeconds(Long contestId, Long userId) {
        Contest contest = contestMapper.getContestById(contestId);
        if (contest == null) return -1;

        Timestamp ts = contestMapper.getUserStartTime(contestId, userId);
        Integer duration = contest.getDuration();
        Instant endTime = contest.getEndTime();
        if (ts == null || duration == null || endTime == null) return -1;
        Instant userStartTime = ts.toInstant();

        // 用户个人截止时间 = 开始时间 + 时长，但不晚于比赛窗口结束时间
        Instant personalEnd = userStartTime.plus(duration, ChronoUnit.MINUTES);
        Instant effectiveEnd = personalEnd.isBefore(endTime) ? personalEnd : endTime;
        long remaining = ChronoUnit.SECONDS.between(Instant.now(), effectiveEnd);
        return Math.max(0, remaining);
    }

    /**
     * 检查用户比赛时间是否已耗尽（含30秒容错窗口给自动提交）
     */
    @Override
    public boolean isUserTimeExpired(Long contestId, Long userId) {
        Contest contest = contestMapper.getContestById(contestId);
        if (contest == null) return true;

        Timestamp ts = contestMapper.getUserStartTime(contestId, userId);
        Integer duration = contest.getDuration();
        Instant endTime = contest.getEndTime();
        if (ts == null || duration == null || endTime == null) return false;
        Instant userStartTime = ts.toInstant();

        // 截止时间取个人时长和比赛窗口结束的较小值
        Instant personalEnd = userStartTime.plus(duration, ChronoUnit.MINUTES);
        Instant effectiveEnd = personalEnd.isBefore(endTime) ? personalEnd : endTime;
        return Instant.now().isAfter(effectiveEnd.plusSeconds(30));
    }

}
