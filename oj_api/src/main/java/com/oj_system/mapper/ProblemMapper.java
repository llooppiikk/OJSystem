package com.oj_system.mapper;

import com.github.pagehelper.Page;
import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.TestCase;
import com.oj_system.pojo.vo.ProblemInfoVO;
import com.oj_system.pojo.vo.ProblemVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
* @author 狗蛋儿
* @description 针对表【problem(题目表)】的数据库操作Mapper
* @createDate 2026-03-05 14:17:26
* @Entity generator.domain.Problem
*/
@Mapper
public interface ProblemMapper{
    /**
     * 添加题目
     * @param problem
     */
    void insert(Problem problem);

    /**
     * 题目条件分页查询
     * @param problemQueryDTO
     * @return
     */
    Page<ProblemVO> getBypage(ProblemQueryDTO problemQueryDTO);

    /**
     * 更新题目信息
     *
     * @param problem
     */
    void update(Problem problem);

    /**
     * 根据id删除题目
     *
     * @param id
     */
    @Update("update problem set status = '2' where id = #{id}")
    void deleteProblemById(Integer id);


    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    @Select("select * from problem where id = #{id}")
    Problem getById(Integer id);

    /**
     * 获取题目信息
     *
     * @param id
     * @return
     */
    ProblemInfoVO getProblemInfoById(Integer id);

    /**
     * 获取题目测试数据
     *
     * @param pid
     * @return
     */
    @Select("select * from test_case where pid = #{pid}")
    List<TestCase> getTestCases(Integer pid);

    /**
     * 获取题目的示例测试用例
     * @param pid 题目ID
     * @return 示例测试用例列表(is_sample=1)
     */
    @Select("SELECT * FROM test_case WHERE pid = #{pid} AND is_sample = 1")
    List<TestCase> getSampleTestCases(Integer pid);

}




