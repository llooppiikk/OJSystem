package com.oj_system.pojo.vo;

import com.oj_system.pojo.entity.ProblemTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemVO implements Serializable {
    private Integer id;
    private String problemId; // 题目编号
    private String title; // 题目标题
    private Integer difficulty; // 难度
    private String source; // 来源
    private String status; // 状态（动态计算：0公开 1私有 3比赛中）
    private List<ProblemTag> tags; // 标签
}
