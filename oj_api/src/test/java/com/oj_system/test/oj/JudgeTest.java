package com.oj_system.test.oj;

import com.oj_system.RunAs;
import com.oj_system.client.oj.JudgeClient;
import com.oj_system.pojo.UserRole;
import com.oj_system.factory.oj.JudgeFactory;
import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.pojo.dto.SubmissionQueryDTO;
import com.oj_system.pojo.dto.TestSampleDTO;
import com.oj_system.test.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

@RunAs(UserRole.STUDENT)
public class JudgeTest extends BaseTest {
    @Test
    public void submitCode(){
        JudgeDTO judgeDTO = JudgeFactory.submitCode();
        JudgeClient.submitCode(judgeDTO)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test
    public void getSubmissionInfo(){
        Long submitId = JudgeFactory.getSubmissionInfo();
        JudgeClient.getSubmissionInfo(submitId)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data.id",equalTo(submitId.intValue()))
                .body("data.userId",notNullValue())
                .body("data.pid",notNullValue())
                .body("data.title",notNullValue())
                .body("data.contestId",notNullValue());
    }
    @Test
    public void getSubmissions(){
        SubmissionQueryDTO submissionQueryDTO = JudgeFactory.getSubmissions();
        JudgeClient.getSubmissions(submissionQueryDTO)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test
    public void testSample(){
        TestSampleDTO testSampleDTO = JudgeFactory.testSample();
        JudgeClient.testSample(testSampleDTO)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data.status",notNullValue())
                .body("data.testCaseResults",notNullValue())
                .body("data.timeUsed",notNullValue())
                .body("data.memoryUsed",notNullValue());
    }
}
