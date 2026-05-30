package com.oj_system.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;

/**
 * @author 狗蛋
 * @date 2025/12/12
 * @description: 提交记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Submission {
    private Long id;
    private Timestamp submitTime;// 提交时间
    private Long userId;// 用户id
    private Integer pid;// 题目主键ID
    private Integer contestId;// 比赛id
    private String code; // 代码
    private String language;// 语言
    private String status;// 状态 (PENDING JUDGING COMPLETED)
    private Boolean fullJudge; // 是否全量评测
    private String errorMessage;// 错误信息
    private Integer timeUsed;// 时间
    private Integer memoryUsed;// 内存
    private Timestamp createTime;
    private Timestamp updateTime;
}
