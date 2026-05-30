package com.oj_judge.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 狗蛋
 * @date 2026/3/2
 * @description: CodeRunResult 类表示代码运行的结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodeRunResult {
    private String stdout;
    private Long timeUsed = 0L;
    private Long memoryUsed = 0L;
}