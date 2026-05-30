package com.oj_system.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 测试示例用例结果VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSampleResultVO {
    private String status; // AC/WA/TLE/MLE/RE/CE/SE
    private List<TestCaseResultVO> testCaseResults;
    private String errorMessage;
    private Long timeUsed;
    private Long memoryUsed;
}
