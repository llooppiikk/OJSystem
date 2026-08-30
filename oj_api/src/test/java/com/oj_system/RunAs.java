package com.oj_system;

import com.oj_system.pojo.UserRole;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 声明当前测试用例以哪个角色身份运行 */
@Retention(RetentionPolicy.RUNTIME)            // 必须 RUNTIME，@BeforeMethod 靠反射读
@Target({ElementType.METHOD, ElementType.TYPE}) // 可标在方法上，也可标在类上
public @interface RunAs {
    UserRole value();
}