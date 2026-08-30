package com.oj_system;

import com.oj_system.pojo.UserRole;

public class UserThread {

    // ThreadLocal：每个线程有独立的副本，并行测试不串
    private static final ThreadLocal CURRENT_ROLE = new ThreadLocal<>();

    /**
     * 设置当前线程的角色
     */
    public static void setRole(UserRole role) {
        CURRENT_ROLE.set(role);
    }

    /**
     * 获取当前线程的角色
     */
    public static UserRole getRole() {
        return (UserRole) CURRENT_ROLE.get();
    }

    /**
     * 清理当前线程的角色（防止内存泄漏和角色泄露）
     */
    public static void clear() {
        CURRENT_ROLE.remove();
    }
}

