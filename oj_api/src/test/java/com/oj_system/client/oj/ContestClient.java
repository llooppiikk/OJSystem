package com.oj_system.client.oj;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.JudgeDTO;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ContestClient  {
    public static Response getContest(Integer pageNum,Integer pageSize,String keyword,Integer contestStatus,Integer type){
        return given()
                .queryParam("pageNum",pageNum)
                .queryParam("pageSize",pageSize)
                .queryParam("keyword",keyword)
                .queryParam("contestStatus",contestStatus)
                .queryParam("type",type)
                .when()
                .get(UrlConfig.handle().userContest()+UrlConfig.handle().getContest());
    }
    public static Response getContestDetail(Long id){
        return given()
                .pathParam("id",id)
                .when()
                .get(UrlConfig.handle().userContest()+UrlConfig.handle().getContestDetail());
    }
    public static Response registerContest(Long contestId){
        return given()
                .contentType(ContentType.URLENC)
                .formParam("contestId",contestId)
                .when()
                .post(UrlConfig.handle().userContest()+UrlConfig.handle().registerContest());
    }
    public static Response getContestProblems(Long contestId){
        return given()
                .queryParam("contestId",contestId)
                .when()
                .get(UrlConfig.handle().userContest()+UrlConfig.handle().getContestProblems());
    }
    public static Response submitInContest(Long contestId, JudgeDTO dto){
        return given()
                .contentType(ContentType.JSON)
                .pathParam("contestId",contestId)
                .body(dto)
                .when()
                .post(UrlConfig.handle().userContest()+UrlConfig.handle().submitInContest());
    }
    public static Response getRanking(Long contestId){
        return given()
                .pathParam("contestId",contestId)
                .when()
                .get(UrlConfig.handle().userContest()+UrlConfig.handle().getRanking());
    }
    public static Response getMyRemainingTime(Long contestId){
        return given()
                .pathParam("contestId",contestId)
                .when()
                .get(UrlConfig.handle().userContest()+UrlConfig.handle().getMyRemainingTime());
    }

}
