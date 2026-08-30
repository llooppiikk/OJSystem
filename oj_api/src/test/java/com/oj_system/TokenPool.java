package com.oj_system;


import com.oj_system.pojo.UserRole;

import java.util.concurrent.ConcurrentHashMap;

public class TokenPool {
    private static final ConcurrentHashMap<UserRole, String> tokenMap = new ConcurrentHashMap<>();

    public static void putToken(UserRole role, String token) {
        tokenMap.put(role, token);
    }

    public static String getToken(UserRole role) {
        String token = tokenMap.get(role);
        if (token == null) {
            throw new IllegalStateException("Token for role " + role + " is not initialized. Please run login first.");
        }
        return token;
    }
}
