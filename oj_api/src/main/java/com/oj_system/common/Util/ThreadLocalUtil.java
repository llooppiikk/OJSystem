package com.oj_system.common.Util;

import com.oj_system.security.CustomUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 用户上下文工具类
 * 用于从 Spring Security 上下文中获取当前登录用户信息
 */
public class ThreadLocalUtil {

    /**
     * 从 SecurityContext 获取当前用户 ID
     */
    public static Long getCurrentId(){
        CustomUserDetails userDetails = (CustomUserDetails) 
            SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getUserId();
    }
}
