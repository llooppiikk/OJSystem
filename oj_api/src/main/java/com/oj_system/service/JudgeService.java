package com.oj_system.service;

import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.pojo.dto.SubmissionQueryDTO;
import com.oj_system.pojo.dto.TestSampleDTO;
import com.oj_system.pojo.entity.JudgeResult;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.vo.SubmissionInfoVO;
import com.oj_system.pojo.vo.SubmissionPageVO;
import com.oj_system.pojo.vo.TestSampleResultVO;

public interface JudgeService {
    /**
     * 提交代码
     * @param judgeDTO 提交代码参数
     * @return 提交代码结果
     */
    Long submitCode(JudgeDTO judgeDTO);

    /**
     * 分页条件查询提交记录列表
     * @param submissionQueryDTO 提交列表参数
     * @return 提交列表结果
     */
    PageResult<SubmissionPageVO> getSubmissionsByPage(SubmissionQueryDTO submissionQueryDTO);

    /**
     * 更新提交记录
     * @param judgeResult 提交结果
     */
    void updateSubmission(JudgeResult judgeResult);

    /**
     * 获取提交记录详情
     * @param submitId 提交记录ID
     * @return 提交记录
     */
    SubmissionInfoVO getSubmissionInfo(Long submitId);

    /**
     * 测试示例用例
     * @param testSampleDTO 测试请求
     * @return 测试结果
     */
    TestSampleResultVO testSample(TestSampleDTO testSampleDTO);

    /**
     * 更新比赛提交记录
     * @param judgeResult 判题结果
     */
    void updateContestSubmission(JudgeResult judgeResult);

}
