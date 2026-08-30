package com.oj_system.factory.oj;

import com.oj_system.pojo.dto.JudgeDTO;

public class ContestFactory {
    public static Integer getContestOfGetPageNum(){
        return 1;
    }
    public static Integer getContestOfGetPageSize(){
        return 10;
    }
    public static String getContestOfGetKeyword(){
        return "加";
    }
    public static Integer getContestOfGetContestStatus(){
        return 0;
    }
    public static Integer getContestOfGetType(){
        return 0;
    }
    public static Long existContestId(){
        return 2L;
    }
    public static Long notExistContestId(){
        return 999999L;
    }
    public static Long submitInContestOfGetContestId(){
        return 2L;
    }

    public static final String VALID_JAVA_CODE =
            "import java.util.Scanner;\n" +
                    "public class Main {\n" +
                    "    public static void main(String[] args) {\n" +
                    "        Scanner sc = new Scanner(System.in);\n" +
                    "        int a = sc.nextInt();\n" +
                    "        int b = sc.nextInt();\n" +
                    "        System.out.println(a + b);\n" +
                    "    }\n" +
                    "}";
    public static JudgeDTO submitInContestOfGetJudgeDTO(){
        return JudgeDTO.builder()
                .pid(1L)
                .code(VALID_JAVA_CODE)
                .language("java")
                .build();
    }
    public static JudgeDTO submitInContestFailJudgeDTO(){
        return JudgeDTO.builder()
                .pid(99999L)
                .code(VALID_JAVA_CODE)
                .language("java")
                .build();
    }
}
