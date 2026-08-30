package com.oj_system.client.oj;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.ProblemQueryDTO;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ProblemClient  {
    public static Response list(ProblemQueryDTO problemQueryDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(problemQueryDTO)
                .when()
                .post(UrlConfig.handle().userProblem()+UrlConfig.handle().problemList());
    }
    public static Response getProblemInfo(Integer id){
        return given()
                .pathParam("id",id)
                .when()
                .get(UrlConfig.handle().userProblem()+UrlConfig.handle().getProblemInfo());
    }
    public static Response getTestCases(Integer pid){
        return given()
                .queryParam("pid",pid)
                .when()
                .get(UrlConfig.handle().userProblem()+UrlConfig.handle().getTestCases());
    }

}
