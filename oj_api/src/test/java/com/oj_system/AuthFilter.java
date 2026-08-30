package com.oj_system;

import com.oj_system.pojo.UserRole;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class AuthFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        // 从当前线程上下文中取角色
        UserRole role = UserThread.getRole();

        // 如果设置了角色，自动注入 Token
        if (role != null) {
            String token = TokenPool.getToken(role);
            requestSpec.header("Authorization", "Bearer " + token);
        }
        Response response = ctx.next(requestSpec, responseSpec);   // 先发一次

        // token 过期 → 自动重登后重试一次
        if (role != null && response.getStatusCode() == 401) {
            AuthSaveToken.loginAndCacheToken(role);                // 重新登录，刷新 TokenPool
            requestSpec.header("Authorization", "Bearer " + TokenPool.getToken(role));
            response = ctx.next(requestSpec, responseSpec);         // 用新 token 重试
        }
        return response;
    }
}

