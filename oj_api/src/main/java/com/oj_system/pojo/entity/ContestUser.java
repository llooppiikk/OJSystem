package com.oj_system.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestUser {
    private Long id;
    private Long contestId;
    private Long userId;
    private Integer score;
    private Integer submitCount;
    private Instant startTime;
}
