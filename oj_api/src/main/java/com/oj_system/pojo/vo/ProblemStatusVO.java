package com.oj_system.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 比赛题目状态VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStatusVO {
    private String displayId;     // 题目显示ID (A/B/C)
    private Integer attempts;     // 尝试次数
    private Boolean isAccepted;   // 是否AC
    private Integer penalty;      // 该题罚时
}
