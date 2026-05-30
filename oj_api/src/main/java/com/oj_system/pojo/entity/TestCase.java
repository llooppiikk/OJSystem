package com.oj_system.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCase {
    private String id;
    private Integer pid;  // 所属题目的主键ID
    private String input;
    private String output;
    private Integer isSample;
    private Timestamp createTime;
    private Timestamp updateTime;
}