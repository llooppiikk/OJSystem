package com.oj_system.client.oj;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.dto.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthClient  {
    public static Response register(RegisterDTO registerDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(registerDTO)
                .when()
                .post(UrlConfig.handle().userAuth()+UrlConfig.handle().register());
    }
    public static Response login(LoginDTO loginDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(loginDTO)
                .when()
                .post(UrlConfig.handle().userAuth()+UrlConfig.handle().login());
    }
    public static Response updatePsw(UpdatePasswordDTO updatePasswordDTO){
        return given()
                .contentType(ContentType.JSON)
                .body(updatePasswordDTO)
                .when()
                .post(UrlConfig.handle().userAuth()+UrlConfig.handle().updatePsw());
    }
}
