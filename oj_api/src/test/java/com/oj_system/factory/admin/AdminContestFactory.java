package com.oj_system.factory.admin;

import com.oj_system.pojo.dto.ContestDTO;

import java.time.Instant;

public class AdminContestFactory {
    public static ContestDTO createContestOfGetContestDTO(){
        return ContestDTO.builder()
                .title("testcontest"+System.currentTimeMillis())
                .description("test")
                .duration(200)
                .visible(0)
                .startTime(Instant.now().plusSeconds(86400))
                .endTime(Instant.now().plusSeconds(86400 + 200L * 60))
                .type(1)
                .password("123456")
                .build();
    }
    public static ContestDTO createContestOfGetContestDTOFailTitle(){
        return ContestDTO.builder()
                .description("test")
                .duration(200)
                .visible(0)
                .startTime(Instant.now())
                .type(1)
                .password("123456")
                .build();
    }
    public static ContestDTO createContestOfGetContestDTOFailStart(){
        return ContestDTO.builder()
                .title("testcontest"+System.currentTimeMillis())
                .description("test")
                .duration(200)
                .visible(0)
                .type(1)
                .password("123456")
                .build();
    }
    public static ContestDTO createContestOfGetContestDTOFailDuration(){
        return ContestDTO.builder()
                .title("testcontest"+System.currentTimeMillis())
                .description("test")
                .startTime(Instant.now())
                .visible(0)
                .type(1)
                .password("123456")
                .build();
    }
    public static Integer getContestOfGetPageNum(){
        return 1;
    }
    public static Integer getContestOfGetPageSize(){
        return 10;
    }
    public static String getContestOfGetKeyword(){
        return "加";
    }
    public static ContestDTO updateContestOfGetUpdateContest(){
        return ContestDTO.builder()
                .title("testcontest1")
                .description("test1")
                .duration(200)
                .visible(0)
                .type(1)
                .password("1234567")
                .build();
    }
    public static ContestDTO updateContestOfGetUpdateContestFail(){
        return ContestDTO.builder()
                .id(99999L)
                .title("testcontest1")
                .description("test1")
                .duration(200)
                .visible(0)
                .type(1)
                .password("1234567")
                .build();
    }
    public static Long deleteContestFail(){return 99999L;}
    public static Long addProblemToContestContestId(){
        return 2L;
    }
    public static Long addProblemToContestFailContestId(){
        return 99999L;
    }
    public static Long addProblemToContestFailPId(){return 99999L;}
    public static Long addProblemToContestOfGetPid(){
        return 1L;
    }
    public static String addProblemToContestOfGetDisplayId(){
        return "P01";
    }
    public static Integer removeProblemFromContestOfGetPid(){
        return 1;
    }
}
