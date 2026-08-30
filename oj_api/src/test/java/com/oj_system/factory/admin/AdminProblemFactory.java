package com.oj_system.factory.admin;

import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.TestCase;

import java.util.ArrayList;
import java.util.List;

public class AdminProblemFactory {
    public static ProblemQueryDTO listOfGetProblemQueryDTO(){
        return ProblemQueryDTO.builder()
                .limit(10)
                .currentPage(1)
                .keyword("加")
                .tagId(List.of(1L,2L))
                .difficulty(1)
                .source("zzcoder")
                .problemVisible(true)
                .build();
    }
    public static Problem addProblem(){
        return Problem.builder()
                .problemId("P1001A"+System.currentTimeMillis())
                .title("三数相加")
                .timeLimit(1000)
                .memoryLimit(200)
                .stackLimit(200)
                .description("内容描述")
                .inputDescription("输入描述")
                .outputDescription("输出描述")
                .source("ojcoder")
                .difficulty(1)
                .hint("备注提醒")
                .status("0")
                .build();
    }
    public static Problem addProblemFailPid(){
        return Problem.builder()
                .title("三数相加")
                .timeLimit(1000)
                .memoryLimit(200)
                .stackLimit(200)
                .description("内容描述")
                .inputDescription("输入描述")
                .outputDescription("输出描述")
                .source("ojcoder")
                .difficulty(1)
                .hint("备注提醒")
                .status("0")
                .build();
    }
    public static Problem addProblemFailTitle(){
        return Problem.builder()
                .problemId("P1001A"+System.currentTimeMillis())
                .timeLimit(1000)
                .memoryLimit(200)
                .stackLimit(200)
                .description("内容描述")
                .inputDescription("输入描述")
                .outputDescription("输出描述")
                .source("ojcoder")
                .difficulty(1)
                .hint("备注提醒")
                .status("0")
                .build();
    }
    public static Problem update(){
        return Problem.builder()
                .problemId("P1002"+System.currentTimeMillis())
                .title("三数相加1")
                .timeLimit(2000)
                .memoryLimit(300)
                .stackLimit(300)
                .description("内容描述1")
                .inputDescription("输入描述1")
                .outputDescription("输出描述1")
                .source("ojcoder1")
                .difficulty(2)
                .hint("备注提醒1")
                .status("1")
                .build();
    }
    public static Problem updateFail(){
        return Problem.builder()
                .id(99999L)
                .problemId("P1002")
                .title("三数相加1")
                .timeLimit(2000)
                .memoryLimit(300)
                .stackLimit(300)
                .description("内容描述1")
                .inputDescription("输入描述1")
                .outputDescription("输出描述1")
                .source("ojcoder1")
                .difficulty(2)
                .hint("备注提醒1")
                .status("1")
                .build();
    }
    public static Long deleteFail(){return 99999L;}
    public static TestCase addTestCase(){
        return TestCase.builder()
                .input("1 2 3")
                .output("6")
                .isSample(1)
                .build();
    }
    public static TestCase addTestCaseFailPid(){
        return TestCase.builder()
                .input("1 2 3")
                .output("6")
                .isSample(1)
                .build();
    }
    public static TestCase addTestCaseFailInput(){
        return TestCase.builder()
                .pid(1L)
                .output("6")
                .isSample(1)
                .build();
    }
    public static TestCase addTestCaseFailOutput(){
        return TestCase.builder()
                .pid(1L)
                .input("1 2 3")
                .isSample(1)
                .build();
    }
    public static Long addTagToProblem(){
        return 1L;
    }
    public static Long addTagToProblemFail(){
        return 99999L;
    }
    public static String addTag(){
        return "必练"+System.currentTimeMillis();
    }
    public static Long deleteTestCaseFail(){return 99999L;}
}
