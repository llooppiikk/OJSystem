package com.oj_system.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * 比赛提交记录实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestSubmission {
    private Long id;
    private Long contestId;           // 比赛ID
    private Long userId;              // 用户ID
    private Integer pid;              // 题目主键ID
    private String displayId;         // 题目显示ID (A/B/C)
    private Long submissionId;        // 关联submission表ID
    private String status;            // 状态
    private Boolean isAccepted;       // 是否AC
    private Integer attempts;         // 尝试次数
    private Timestamp firstAcTime;    // 首次AC时间
    private Integer penalty;          // 罚时(分钟)
    private Timestamp submitTime;     // 提交时间
}
