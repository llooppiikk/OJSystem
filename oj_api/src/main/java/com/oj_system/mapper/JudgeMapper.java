package com.oj_system.mapper;

import com.github.pagehelper.Page;
import com.oj_system.pojo.dto.SubmissionQueryDTO;
import com.oj_system.pojo.entity.Submission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj_system.pojo.vo.SubmissionInfoVO;
import com.oj_system.pojo.vo.SubmissionPageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author 狗蛋儿
* @description 针对表【submission】的数据库操作Mapper
* @createDate 2026-03-05 14:17:26
* @Entity generator.domain.Submission
*/
@Mapper
public interface JudgeMapper {

    /**
     * 分页条件查询提交记录列表
     * @param submissionQueryDTO
     * @return
     */
    Page<SubmissionPageVO> getSubmissionsByPage(SubmissionQueryDTO submissionQueryDTO);

    /**
     * 插入提交记录
     * @param submission
     */
    void insertSubmission(Submission submission);

    /**
     * 更新提交记录
     */
    void updateSubmission(Submission submission);

    /**
     * 获取提交记录详情
     * @param submitId
     * @return
     */
//    @Select("select * from submission where id = #{submitId}")
    SubmissionInfoVO getSubmissionInfoById(Long submitId);

    /**
     * 根据ID查询Submission实体
     */
    @Select("SELECT * FROM submission WHERE id = #{id}")
    Submission getSubmissionById(Long id);

    /**
     * 查询超时的PENDING/JUDGING提交ID列表
     */
    List<Long> findStuckPendingSubmissions(@Param("minutes") int minutes);

}





