package com.oj_system.service;

import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.TestCase;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.vo.ProblemInfoVO;
import com.oj_system.pojo.vo.ProblemVO;

import java.util.List;

public interface ProblemService {
    /**
     * 添加题目
     *
     * @param problem
     */
    Problem addProblem(Problem problem);

    /**
     * 题目条件分页查询
     *
     * @param problemQueryDTO
     * @return
     */
    PageResult<ProblemVO> page(ProblemQueryDTO problemQueryDTO);

    PageResult<ProblemVO> pageForAdmin(ProblemQueryDTO problemQueryDTO);

    /**
     * 更新题目信息
     *
     * @param problem
     */
    void update(Problem problem);

    /**
     * 删除题目
     *
     * @param id
     */
    void deleteProblemWithTags(Long id);

    /**
     * 获取单个题目信息
     * @param id
     * @return
     */
    ProblemInfoVO getProblemInfo(Integer id);

    /**
     * 添加标签到题目
     * @param pid
     * @param tagId
     */
    void addTagToProblem(Long pid, Long tagId);

    /**
     * 删除题目上的标签
     * @param pid
     * @param tagId
     */
    void deleteTagFromProblem(Long pid, Long tagId);

    /**
     * 为题目添加测试用例
     * @param testCase
     */
    TestCase addTestCase(TestCase testCase);

    /**
     * 删除测试用例
     * @param id
     */
    void deleteTestCase(Long id);

    /**
     * 获取题目的测试用例
     * @param pid
     * @return
     */
    List<TestCase> getTestCases(Integer pid);
}
