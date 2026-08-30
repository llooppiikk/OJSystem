package com.oj_system.factory.admin;

import com.oj_system.pojo.entity.Role;
import io.swagger.v3.oas.models.security.SecurityScheme;

public class AdminAuthFactory {
    public static String addRoleOfGetRoleName(){
        return "主任_" + System.currentTimeMillis();
    }
    public static String addRoleFailureOfGetRoleName(){
        return "student";
    }
    public static String addRoleOfGetDescription(){
        return "管老师与学生";
    }
    public static Role updateRoleOfGetRole(){
        return Role.builder().description("校长描述").name("校长_" + System.currentTimeMillis()).build();
    }
    public static Role updateRoleFailureOfGetRole(){
        return Role.builder().id(10000L).description("校长描述").name("校长_" + System.currentTimeMillis()).build();
    }
    public static Long deleteRoleFailure(){
        return 10000L;
    }
    public static Long addPermissionToRoleOfGetRoleId(){return 2L;}
    public static Integer addPermissionToRoleOfGetPermissionId(){return 1;}

    public static Long addPermissionToRoleFailureByRoleId(){return 99999L;}
    public static Integer addPermissionToRoleFailureByPermissionId(){return 99999;}
    public static Long addRoleToUserOfGetUserId(){return 1L;}
    public static Long addRoleToUserOfGetRoleId(){return 2L;}

    public static Long addRoleToUserFailureUserId(){return 99999L;}
    public static Long addRoleToUserFailureRoleId(){return 99999L;}
    public static String searchUsersOfGetKeyword(){return "学";}
    public static Long removeRoleFromUserOfGetUserId(){return 1L;}
}
