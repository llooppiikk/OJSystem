package com.oj_system.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 评测参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JudgeDTO {
    private Integer pid;  // 题目主键ID
    private String code;
    private String language;
    private Long contestId; // 比赛ID，非比赛提交为null或0
}
