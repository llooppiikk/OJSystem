package com.oj_system.common.constant;

public class RedisKeyConstants {
    //登录相关
    public static final String LOGIN_TOKEN = "login:token:%s"; // 用户登录Token
    public static final String LOGIN_CAPTCHA = "login:captcha:%s";
    public static final String JWT_TOKEN = "jwt:token:";

    //验证码相关
    public static final String REGISTER_EMAIL_CODE = "register:email-code:";
    public static final String LOGIN_EMAIL_CODE = "login:email-code:";
    public static final String RESET_PASSWORD_EMAIL_CODE = "reset-password:email-code:";
    public static final String CHANGE_EMAIL_CODE = "change-email:email-code:"; // 新增


    //用户相关
    public static final String USER_INFO = "user:info:%s"; // 用户基础信息缓存
}
