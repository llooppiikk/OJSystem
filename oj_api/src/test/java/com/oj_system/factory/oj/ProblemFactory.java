package com.oj_system.factory.oj;

import com.oj_system.pojo.dto.ProblemQueryDTO;

import java.util.List;

public class ProblemFactory {
    public static ProblemQueryDTO list(){
        return ProblemQueryDTO.builder()
                .limit(10)
                .currentPage(1)
                .keyword("加")
                .tagId(List.of(1L))
                .difficulty(1)
                .source("zzcoder")
                .problemVisible(true)
                .createUser(1L)
                .build();
    }
    public static Integer getProblemInfo(){
        return 2;
    }
    public static Integer getTestCases(){
        return 1;
    }
}
