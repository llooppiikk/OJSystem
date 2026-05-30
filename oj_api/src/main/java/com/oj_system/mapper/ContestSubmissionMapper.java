package com.oj_system.mapper;

import com.oj_system.pojo.entity.ContestSubmission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 比赛提交记录Mapper
 */
@Mapper
public interface ContestSubmissionMapper {

    /**
     * 插入比赛提交记录
     */
    void insert(ContestSubmission contestSubmission);

    /**
     * 更新比赛提交记录
     */
    void update(ContestSubmission contestSubmission);

    /**
     * 根据比赛、用户、题目查询提交记录
     */
    @Select("SELECT * FROM contest_submission WHERE contest_id = #{contestId} AND user_id = #{userId} AND pid = #{pid} ORDER BY id DESC LIMIT 1")
    ContestSubmission getByContestUserProblem(@Param("contestId") Long contestId, 
                                               @Param("userId") Long userId, 
                                               @Param("pid") Integer pid);
}
