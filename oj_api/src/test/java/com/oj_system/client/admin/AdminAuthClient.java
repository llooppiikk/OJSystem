package com.oj_system.client.admin;

import com.oj_system.UrlConfig;
import com.oj_system.pojo.entity.Role;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class AdminAuthClient {
    public static Response addRole(String roleName,String description){
        return  given().
                contentType(ContentType.URLENC).
                formParam("roleName",roleName).
                formParam("description",description).
                when().
                post(UrlConfig.handle().adminAuth()+UrlConfig.handle().curdOfRole());
    }

    public static Response updateRole(Role role){
        return  given().
                contentType(ContentType.JSON).
                body(role).
                when().
                put(UrlConfig.handle().adminAuth()+UrlConfig.handle().curdOfRole());
    }

    public static Response deleteRole(Long id){
        return  given().
                queryParam("id",id).
                when().
                delete(UrlConfig.handle().adminAuth()+UrlConfig.handle().curdOfRole());
    }

    public static Response getRoles(){
        return  given().
                when().
                get(UrlConfig.handle().adminAuth()+UrlConfig.handle().curdOfRole());
    }
    public static Response getPermissions(){
        return  given().
                when().
                get(UrlConfig.handle().adminAuth()+UrlConfig.handle().getPermissions());
    }
    public static Response addPermissionToRole(Long roleId, Integer permissionId){
        return  given().
                contentType(ContentType.URLENC).
                formParam("roleId",roleId).
                formParam("permissionId",permissionId).
                when().
                post(UrlConfig.handle().adminAuth()+UrlConfig.handle().addPermissionToRole());
    }
    public static Response addRoleToUser(Long roleId, Long userId){
        return  given().
                contentType(ContentType.URLENC).
                formParam("roleId",roleId).
                formParam("userId",userId).
                when().
                post(UrlConfig.handle().adminAuth()+UrlConfig.handle().addRoleToUser());
    }
    public static Response searchUsers(String keyword){
        return  given().
                queryParam("keyword",keyword).
                when().
                get(UrlConfig.handle().adminAuth()+UrlConfig.handle().searchUsers());
    }
    public static Response removeRoleFromUser(Long roleId,Long userId){
        return  given().
                queryParam("roleId",roleId).
                queryParam("userId",userId).
                when().
                delete(UrlConfig.handle().adminAuth()+UrlConfig.handle().removeRoleFromUser());
    }
    public static Response getRolePermissions(Long roleId) {
        return given()
                .pathParam("roleId", roleId)
                .when()
                .get(UrlConfig.handle().adminAuth() + UrlConfig.handle().getRolePermissions());
    }
    public static Response getRoleUsers(Long roleId){
        return  given().
                pathParam("roleId",roleId).
                when().
                get(UrlConfig.handle().adminAuth()+UrlConfig.handle().getRoleUsers());
    }
}
