package com.oj_system.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.common.constant.PermissionConstants;
import com.oj_system.exception.model.BizException;
import com.oj_system.mapper.ProblemMapper;
import com.oj_system.mapper.ProblemTagMapper;
import com.oj_system.mapper.UserMapper;
import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.TestCase;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.vo.ProblemInfoVO;
import com.oj_system.pojo.vo.ProblemVO;
import com.oj_system.service.ProblemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 题目服务实现类
 */
@Service
@Slf4j
public class ProblemServiceImpl implements ProblemService {

    @Autowired
    ProblemMapper problemMapper;

    @Autowired
    ProblemTagMapper problemTagMapper;

    @Autowired
    UserMapper userMapper;
    
    /**
     * 添加题目
     *
     * @param problem
     */
    public Problem addProblem(Problem problem) {
        // 参数校验
        if (problem.getProblemId() == null || problem.getProblemId().trim().isEmpty()) {
            throw new BizException("题目ID不能为空");
        }
        if (problem.getTitle() == null || problem.getTitle().trim().isEmpty()) {
            throw new BizException("题目标题不能为空");
        }
        
        try {
            Long id = ThreadLocalUtil.getCurrentId();
            problem.setCreateUser(id);
            problem.setUpdateUser(id);
            problemMapper.insert(problem);
            log.info("题目添加成功: problemId={}, title={}", problem.getProblemId(), problem.getTitle());
        } catch (DuplicateKeyException e) {
            log.warn("题目ID重复: {}", problem.getProblemId());
            throw new BizException("题目ID已存在");
        } catch (Exception e) {
            log.error("添加题目失败", e);
            throw new BizException("添加题目失败，请检查输入");
        }
        return problem;
    }

    /**
     * 题目条件分页查询
     *
     * @param problemQueryDTO
     * @return
     */
    public PageResult<ProblemVO> page(ProblemQueryDTO problemQueryDTO) {
        PageHelper.startPage(problemQueryDTO.getCurrentPage(), problemQueryDTO.getLimit());
        Page<ProblemVO> res = problemMapper.getBypage(problemQueryDTO);
        return new PageResult<>(res.getTotal(), res.getResult());
    }

    @Override
    public PageResult<ProblemVO> pageForAdmin(ProblemQueryDTO problemQueryDTO) {
        // 管理员可看到全部题目，教师只能看到自己创建的
        var authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> PermissionConstants.PROBLEM_LIST_ALL.equals(a.getAuthority()));
        if (!isAdmin) {
            problemQueryDTO.setCreateUser(ThreadLocalUtil.getCurrentId());
        }
        PageHelper.startPage(problemQueryDTO.getCurrentPage(), problemQueryDTO.getLimit());
        Page<ProblemVO> res = problemMapper.getBypage(problemQueryDTO);
        return new PageResult<>(res.getTotal(), res.getResult());
    }

    /**
     * 更新题目信息
     *
     * @param problem
     */
    public void update(Problem problem) {
        // 验证题目是否存在
        Problem existingProblem = problemMapper.getById(problem.getId());
        if (existingProblem == null) {
            throw new BizException("题目不存在");
        }
        
        problem.setUpdateUser(ThreadLocalUtil.getCurrentId()); // 更新人为当前用户
        problemMapper.update(problem);
        
        log.info("题目更新成功: id={}, title={}", problem.getId(), problem.getTitle());
    }

    /**
     * 删除题目
     *
     * @param pid 题目id
     */
    @Transactional
    public void deleteProblemWithTags(Long pid) {
        // 验证题目是否存在
        Problem existingProblem = problemMapper.getById(pid);
        if (existingProblem == null) {
            throw new BizException("题目不存在");
        }
        
        problemMapper.deleteProblemById(pid);
        log.info("题目删除成功: id={}", pid);
    }

    /**
     * 获取单个题目信息
     * 这里我的设计是通过联查将题目的标签信息和创建人信息一起查出来
     * 这样的好处是只需要一次数据库查询就可以将所有信息查出来
     * 当然也可以分开查，但是会有多次查询
     * 由于查看题目是一个比较频繁的操作，所以这里我选择一次查出来，效率更高
     *
     * @param id 题目id
     * @return ProblemInfoVO
     */
    public ProblemInfoVO getProblemInfo(Integer id) {
        return problemMapper.getProblemInfoById(id);
    }

    /**
     * 添加标签到题目
     * @param pid
     * @param tagId
     */
    public void addTagToProblem(Long pid, Long tagId) {
        // 验证题目和标签是否存在
        Problem problem = problemMapper.getById(pid);
        if (problem == null) {
            throw new BizException("题目不存在");
        }
        
        try {
            problemTagMapper.addTagToProblem(tagId, pid);
            log.info("添加标签成功: pid={}, tagId={}", pid, tagId);
        } catch (DuplicateKeyException e) {
            throw new BizException("该标签已存在");
        } catch (Exception e) {
            log.error("添加标签失败", e);
            throw new BizException("添加标签失败");
        }
    }

    /**
     * 删除题目上的标签
     * @param pid
     * @param tagId
     */
    public void deleteTagFromProblem(Long pid, Long tagId) {
        // 验证题目是否存在
        Problem problem = problemMapper.getById(pid);
        if (problem == null) {
            throw new BizException("题目不存在");
        }
        
        problemTagMapper.deleteTagFromProblem(pid, tagId);
        log.info("删除标签成功: pid={}, tagId={}", pid, tagId);
    }

    /**
     * 为题目添加测试用例
     * @param testCase
     */
    public TestCase addTestCase(TestCase testCase) {
        // 参数校验
        if (testCase.getPid() == null) {
            throw new BizException("题目ID不能为空");
        }
        if (testCase.getInput() == null || testCase.getInput().trim().isEmpty()) {
            throw new BizException("输入数据不能为空");
        }
        if (testCase.getOutput() == null || testCase.getOutput().trim().isEmpty()) {
            throw new BizException("输出数据不能为空");
        }
        
        // 验证题目是否存在
        Problem problem = problemMapper.getById(testCase.getPid());
        if (problem == null) {
            throw new BizException("题目不存在");
        }
        
        try {
            problemTagMapper.addTestCase(testCase);
            log.info("添加测试用例成功: pid={}", testCase.getPid());
        } catch (Exception e) {
            log.error("添加测试用例失败", e);
            throw new BizException("添加测试用例失败");
        }
        return testCase;
    }

    /**
     * 删除测试用例
     * @param id
     */
    public void deleteTestCase(Long id) {
        // 验证测试用例是否存在
        TestCase testCase = problemTagMapper.getTestCaseById(id);
        if (testCase == null) {
            throw new BizException("测试用例不存在");
        }
        
        problemTagMapper.deleteTestCase(id);
        log.info("删除测试用例成功: id={}", id);
    }

    /**
     * 获取题目的测试用例
     * @param pid
     * @return
     */
    public List<TestCase> getTestCases(Integer pid) {
        List<TestCase> allTestCases = problemTagMapper.getTestCases(pid);
        
        try {
            boolean canManageTestCase = SecurityContextHolder
                    .getContext().getAuthentication().getAuthorities().stream()
                    .anyMatch(a -> PermissionConstants.PROBLEM_ADD_TEST_CASE.equals(a.getAuthority()));

            if (!canManageTestCase) {
                // 学生只能看到示例测试用例 (isSample = 1)
                return allTestCases.stream()
                        .filter(testCase -> testCase.getIsSample() != null && testCase.getIsSample() == 1)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("获取用户角色失败", e);
            throw new BizException("系统异常，请稍后重试");
        }
        
        // 老师/管理员可以看到所有测试用例
        return allTestCases;
    }


}
