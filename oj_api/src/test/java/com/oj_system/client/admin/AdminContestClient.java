package com.oj_system.client.admin;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.ContestDTO;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AdminContestClient  {
    public static Response createContest(ContestDTO contestDTO){
        return given().
                contentType(ContentType.JSON).
                body(contestDTO).
                when().
                post(UrlConfig.handle().adminContest()+UrlConfig.handle().createContest());
    }
    public static Response getContest(Integer pageNum,Integer pageSize,String keyword){
        return given().
                queryParam("pageNum",pageNum).
                queryParam("pageSize",pageSize).
                queryParam("keyword",keyword).
                when().
                get(UrlConfig.handle().adminContest()+UrlConfig.handle().adminGetContest());
    }
    public static Response updateContest(ContestDTO contestDTO){
        return given().
                contentType(ContentType.JSON).
                body(contestDTO).
                when().
                put(UrlConfig.handle().adminContest()+UrlConfig.handle().updateContest());
    }
    public static Response deleteContest(Long id){
        return given().
                pathParam("id",id).
                when().
                delete(UrlConfig.handle().adminContest()+UrlConfig.handle().deleteContest());
    }
    public static Response addProblemToContest(Long contestId, Long pid, String displayId){
        return given().
                contentType(ContentType.URLENC).
                formParam("contestId",contestId).
                formParam("pid",pid).
                formParam("displayId",displayId).
                when().
                post(UrlConfig.handle().adminContest()+UrlConfig.handle().addProblemToContest());
    }
    public static Response removeProblemFromContest(Long contestId, Integer pid){
        return given().
                queryParam("contestId",contestId).
                queryParam("pid",pid).
                when().
                delete(UrlConfig.handle().adminContest()+UrlConfig.handle().removeProblemFromContest());
    }
}
