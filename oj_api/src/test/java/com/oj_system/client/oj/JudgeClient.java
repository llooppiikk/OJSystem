package com.oj_system.client.oj;


import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.pojo.dto.SubmissionQueryDTO;
import com.oj_system.pojo.dto.TestSampleDTO;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class JudgeClient  {
    public static Response submitCode(JudgeDTO JudgeDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(JudgeDTO)
                .when()
                .post(UrlConfig.handle().userJudge()+UrlConfig.handle().submitCode());
    }
    public static Response getSubmissionInfo(Long submitId){
        return given()
                .pathParam("submitId",submitId)
                .when()
                .get(UrlConfig.handle().userJudge()+UrlConfig.handle().getSubmissionInfo());
    }
    public static Response getSubmissions(SubmissionQueryDTO submissionQueryDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(submissionQueryDTO)
                .when()
                .post(UrlConfig.handle().userJudge()+UrlConfig.handle().getSubmissions());
    }
    public static Response testSample(TestSampleDTO testSampleDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(testSampleDTO)
                .when()
                .post(UrlConfig.handle().userJudge()+UrlConfig.handle().testSample());
    }
}
