package com.oj_system.factory.oj;

import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.pojo.dto.SubmissionQueryDTO;
import com.oj_system.pojo.dto.TestSampleDTO;

public class JudgeFactory {

    /** 题目1「两数之和」的可通过代码 */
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

    public static JudgeDTO submitCode(){
        return JudgeDTO.builder()
                .pid(1L)
                .code(VALID_JAVA_CODE)
                .language("java")
                .build();
    }
    public static Long getSubmissionInfo(){
        return 26L;
    }
    public static SubmissionQueryDTO getSubmissions(){
        return SubmissionQueryDTO.builder()
                .limit(10)
                .currentPage(1)
                .pid(1)
                .username("mmmm")
                .status("AC")
                .language("java")
                .build();
    }
    public static TestSampleDTO testSample(){
        return TestSampleDTO.builder()
                .pid(1L)
                .code(VALID_JAVA_CODE)
                .language("java")
                .build();
    }

}
