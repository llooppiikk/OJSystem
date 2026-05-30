package com.oj_system.pojo.dto;

import lombok.Data;

/**
 * Judger返回的单个用例结果
 */
@Data
public class JudgerCaseResult {
    private int id;
    private Long timeUsed;
    private Long memoryUsed;
    private String status; // Judger枚举序列化后为String
    private String errorMessage;
}
