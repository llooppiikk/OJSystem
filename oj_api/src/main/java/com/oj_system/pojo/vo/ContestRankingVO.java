package com.oj_system.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 比赛排行榜VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestRankingVO {
    private Integer rank;                    // 排名
    private Long userId;                     // 用户ID
    private String username;                 // 用户名
    private Long solvedCount;                // AC题数
    private Long totalTimeSeconds;           // 总用时（秒）
    private List<ProblemStatusVO> problemDetails; // 每题详细状态
}
