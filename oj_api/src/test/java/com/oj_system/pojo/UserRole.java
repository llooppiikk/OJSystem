package com.oj_system.pojo;

public enum UserRole {
    STUDENT("student", "student1", "123456"),
    TEACHER("teacher", "teacher1", "123456"),
    ADMIN("admin", "goudan", "666666");

    private final String roleCode;
    private final String username;
    private final String password;

    UserRole(String roleCode, String username, String password) {
        this.roleCode = roleCode;
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRoleCode() {
        return roleCode;
    }
}