package com.oj_system.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单个测试用例结果VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCaseResultVO {
    private int index;          // 第几个测试用例
    private Long timeUsed;      // 耗时(毫秒)
    private Long memoryUsed;    // 内存(KB)
    private String status;      // AC/WA/TLE等
    private String errorMessage; // 错误信息
}
