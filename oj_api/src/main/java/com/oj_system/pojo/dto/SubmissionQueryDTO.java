package com.oj_system.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 狗蛋
 * @date 2025/12/12
 * @description: 提交记录查询DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionQueryDTO {
    private Integer limit;// 每页限制数量
    private Integer currentPage;// 当前页码
    private Integer pid;// 题目主键ID
    private Long userId;// 用户ID（非管理员自动设置为当前用户）
    private String username;// 用户名
    private String status;// 结果 (AC, WA, TLE, MLE, RE, CE)
    private String language;// 语言
}
