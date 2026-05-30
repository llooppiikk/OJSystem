package com.oj_system.pojo.dto;

import lombok.Data;

import java.util.List;

/**
 * Judger返回的判题结果数据
 */
@Data
public class JudgerResultData {
    private Long taskId;
    private String status; // Judger枚举序列化后为String
    private List<JudgerCaseResult> testCaseResults;
    private Boolean fullJudge;
    private String errorMessage;
    private Long timeUsed;
    private Long memoryUsed;
}
