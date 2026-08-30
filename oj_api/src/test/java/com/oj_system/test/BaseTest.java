package com.oj_system.test;

import com.oj_system.*;

import java.lang.reflect.Method;
import com.oj_system.pojo.UserRole;
import io.restassured.RestAssured;
import io.restassured.config.DecoderConfig;
import io.restassured.config.EncoderConfig;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

    public class BaseTest {

        @BeforeSuite
        public void initTestSuite() {
            // 1. 设置全局基础地址
            RestAssured.baseURI = UrlConfig.handle().baseUrl();

            // 2. 初始化所有角色 Token
            System.out.println("=== 开始初始化测试身份令牌池 ===");
            AuthSaveToken.loginAndCacheToken(UserRole.STUDENT);
            AuthSaveToken.loginAndCacheToken(UserRole.TEACHER);
            AuthSaveToken.loginAndCacheToken(UserRole.ADMIN);
            System.out.println("=== 所有角色令牌初始化完成 ===");

            // 3. ⭐ 注册全局鉴权过滤器（核心改动）
            RestAssured.filters(new AuthFilter());

            // 4. ⭐ 全局 UTF-8 编码：RestAssured 默认用 ISO-8859-1 编码表单参数，中文会变成 ??
            RestAssured.config = RestAssured.config()
                    .encoderConfig(EncoderConfig.encoderConfig().defaultContentCharset("UTF-8"))
                    .decoderConfig(DecoderConfig.decoderConfig().defaultContentCharset("UTF-8"));
        }
        // ★ 新增：每个测试方法执行前，读取注解声明并设置角色
        @BeforeMethod
        public void initRole(Method method) {
            // 1. 先看方法上的 @RunAs
            RunAs runAs = method.getAnnotation(RunAs.class);
            // 2. 方法上没有，再看类上的 @RunAs（方法优先于类）
            if (runAs == null) {
                runAs = getClass().getAnnotation(RunAs.class);
            }
            // 3. 有注解才设置；没有则保持「未登录/匿名」，供越权、负向用例使用
            if (runAs != null) {
                UserThread.setRole(runAs.value());
            }
        }
        // 每个测试方法结束后清理角色上下文，防止串用
        @AfterMethod
        public void clearContext() {
            UserThread.clear();
        }
    }

