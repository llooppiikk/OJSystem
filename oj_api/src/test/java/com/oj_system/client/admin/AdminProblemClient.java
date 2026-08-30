package com.oj_system.client.admin;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.TestCase;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AdminProblemClient  {
    public static Response list(ProblemQueryDTO queryDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(queryDTO)
                .when()
                .post(UrlConfig.handle().adminProblem()+UrlConfig.handle().list());
    }
    public static Response addProblem(Problem problem){
        return given()
                .contentType(ContentType.JSON)
                .body(problem)
                .when()
                .post(UrlConfig.handle().adminProblem()+UrlConfig.handle().addProblem());
    }
    public static Response update(Problem problem){
        return given()
                .contentType(ContentType.JSON)
                .body(problem)
                .when()
                .put(UrlConfig.handle().adminProblem()+UrlConfig.handle().update());
    }
    public static Response delete(Long id){
        return given()
                .pathParam("id",id)
                .when()
                .delete(UrlConfig.handle().adminProblem()+UrlConfig.handle().delete());
    }
    public static Response addTagToProblem(Long pid, Long tagId){
        return given()
                .queryParam("pid",pid)
                .queryParam("tagId",tagId)
                .when()
                .put(UrlConfig.handle().adminProblem()+UrlConfig.handle().addTagToProblem());
    }
    public static Response deleteTagFromProblem(Long pid,Long tagId){
        return given()
                .queryParam("pid",pid)
                .queryParam("tagId",tagId)
                .when()
                .delete(UrlConfig.handle().adminProblem()+UrlConfig.handle().deleteTagFromProblem());
    }
    public static Response addTestCase(TestCase testCase){
        return given()
                .contentType(ContentType.JSON)
                .body(testCase)
                .when()
                .post(UrlConfig.handle().adminProblem()+UrlConfig.handle().addTestCase());
    }
    public static Response deleteTestCase(Long id){
        return given()
                .queryParam("id",id)
                .when()
                .delete(UrlConfig.handle().adminProblem()+UrlConfig.handle().deleteTestCase());
    }
    public static Response listTags(){
        return given()
                .when()
                .get(UrlConfig.handle().adminProblem()+UrlConfig.handle().listTags());
    }
    public static Response addTag(String name){
        return given()
                .contentType(ContentType.URLENC)
                .formParam("name",name)
                .when()
                .post(UrlConfig.handle().adminProblem()+UrlConfig.handle().addTag());
    }
    public static Response deleteTag(Long id){
        return given()
                .pathParam("id",id)
                .when()
                .delete(UrlConfig.handle().adminProblem()+UrlConfig.handle().deleteTag());
    }
}
