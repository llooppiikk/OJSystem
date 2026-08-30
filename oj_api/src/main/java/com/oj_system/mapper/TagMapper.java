package com.oj_system.mapper;

import com.oj_system.pojo.entity.ProblemTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author 狗蛋儿
* @description 针对表【tag(题目标签表)】的数据库操作Mapper
* @createDate 2026-03-05 14:17:26
* @Entity generator.domain.Tag
*/
@Mapper
public interface TagMapper {

    /**
     * 新增标签
     * @param
     */
    @Insert("insert into tag (name) values (#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ProblemTag tag);

    /**
     * 根据id删除标签
     * @param id
     */
    @Delete("delete from tag where id = #{id}")
    void deleteById(Long id);


    /**
     * 获取所有标签
     */
    @Select("select * from tag")
    List<ProblemTag> list();

}




