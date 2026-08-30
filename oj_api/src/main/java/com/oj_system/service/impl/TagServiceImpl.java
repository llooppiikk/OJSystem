package com.oj_system.service.impl;

import com.oj_system.mapper.TagMapper;
import com.oj_system.pojo.entity.ProblemTag;
import com.oj_system.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zazhi
 * @date 2024/11/7
 * @description: 题目标签相关业务
 */

@Service
public class TagServiceImpl implements TagService {

    @Autowired
    TagMapper tagMapper;

    /**
     * 新增标签
     * @param name
     */
    public ProblemTag insert(String name) {
        ProblemTag tag = ProblemTag.builder().name(name).build();
        tagMapper.insert(tag);
        return tag;
    }

    /**
     * 根据id删除题目标签
     * @param id
     */
    public void deletById(Long id) {
       tagMapper.deleteById(id);
    }


    /**
     * 获取所有标签
     */
    public List<ProblemTag> list() {
        return tagMapper.list();
    }
}
