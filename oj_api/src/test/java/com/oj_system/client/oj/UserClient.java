package com.oj_system.client.oj;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.UpdateEmailDTO;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient  {
    public static Response findUserInfo(){
        return given()
                .when()
                .get(UrlConfig.handle().user()+UrlConfig.handle().findUserInfo());
    }
    public static Response updateEmail(UpdateEmailDTO updateEmailDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(updateEmailDTO)
                .when()
                .put(UrlConfig.handle().user()+UrlConfig.handle().updateEmail());
    }
    public static Response updateAvater(String avatarUrl){
        return given()
                .queryParam("avatarUrl",avatarUrl)
                .when()
                .put(UrlConfig.handle().user()+UrlConfig.handle().updateAvater());
    }
}
