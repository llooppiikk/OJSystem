package com.oj_system;

import com.oj_system.pojo.UserRole;
import com.oj_system.pojo.dto.LoginDTO;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthSaveToken {

    private static final String LOGIN_URL = UrlConfig.handle().userAuth() + "/login";

    public static void loginAndCacheToken(UserRole role) {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setIdentification(role.getUsername());
        loginDTO.setPassword(role.getPassword());

        Response response = given()
                .contentType(ContentType.JSON)
                .body(loginDTO)
                .when()
                .post(LOGIN_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        System.out.println("登录返回完整内容：" + response.asString());
        String token = response.jsonPath().getString("data");

        if (token == null || token.isEmpty()) {
            throw new RuntimeException("Failed to retrieve token for role: " + role);
        }

        TokenPool.putToken(role, token);
        System.out.println("Successfully cached token for role: " + role.getRoleCode());
    }
}
