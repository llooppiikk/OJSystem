package com.oj_system.service;


import com.oj_system.pojo.entity.ProblemTag;

import java.util.List;

public interface TagService {
    /**
     * 新增标签
     * @param name
     */
    ProblemTag insert(String name);

    /**
     * 根据id删除题目标签
     * @param id
     */
    void deletById(Long id);

    /**
     * 获取所有标签
     */
    List<ProblemTag> list();

}
