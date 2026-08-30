package com.oj_system.mapper;

/**
* @author 狗蛋儿
* @description 针对表【problem_tag(题目标签表)】的数据库操作Mapper
* @createDate 2026-03-05 14:17:26
* @Entity generator.domain.ProblemTag
*/

import com.oj_system.pojo.entity.ProblemTag;
import com.oj_system.pojo.entity.TestCase;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProblemTagMapper {

    /**
     * 根据题目id删除与标签的关联
     * @param pid
     */
    @Delete("delete from problem_tag where pid = #{pid}")
    void deleteTagByProblemId(Integer pid);

    /**
     * 根据题目id查询题目的标签
     * @param pid
     * @return
     */
    @Select("select t.* from tag t left outer join problem_tag p_t on p_t.tid = t.id where p_t.pid = #{pid}")
    List<ProblemTag> getTagByProblemId(Integer pid);

    /**
     * 添加标签到题目
     * @param tid
     * @param pid
     */
    @Insert("insert into problem_tag (pid, tid) values (#{pid}, #{tid})")
    void addTagToProblem( Long tid, Long pid);

    /**
     * 删除题目上的标签
     * @param pid
     * @param tid
     */
    @Delete("delete from problem_tag where pid = #{pid} and tid = #{tid}")
    void deleteTagFromProblem(Long pid, Long tid);

    /**
     * 为题目添加测试用例
     * @param testCase
     */
    @Insert("insert into test_case (pid, input, output, is_sample) values (#{pid}, #{input}, #{output}, #{isSample})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void addTestCase(TestCase testCase);

    /**
     * 删除测试用例
     * @param id
     */
    @Delete("delete from test_case where id = #{id}")
    void deleteTestCase(Long id);

    /**
     * 获取题目的测试用例
     * @param pid
     * @return
     */
    @Select("select * from test_case where pid = #{pid}")
    List<TestCase> getTestCases(Integer pid);
    
    /**
     * 根据ID查询测试用例
     * @param id
     * @return
     */
    @Select("select * from test_case where id = #{id}")
    TestCase getTestCaseById(Long id);
}




