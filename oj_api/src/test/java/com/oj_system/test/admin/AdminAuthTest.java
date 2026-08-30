package com.oj_system.test.admin;

import com.oj_system.RunAs;
import com.oj_system.client.admin.AdminAuthClient;
import com.oj_system.factory.admin.AdminAuthFactory;
import com.oj_system.pojo.entity.Role;
import com.oj_system.test.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static com.oj_system.pojo.UserRole.ADMIN;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

@RunAs(ADMIN)
public class AdminAuthTest extends BaseTest {

    private final ThreadLocal<List<Long>> createdIds = ThreadLocal.withInitial(ArrayList::new);

    @BeforeMethod(groups = "needs")
    public void createRole() {
        createdIds.get().clear();              // 防御性清空，兜底上一轮异常
        String roleName = AdminAuthFactory.addRoleOfGetRoleName();
        String description = AdminAuthFactory.addRoleOfGetDescription();
        Long id = AdminAuthClient.addRole(roleName,description).jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }

    @AfterMethod
    public void cleanAll() {
        for (Long id : createdIds.get()) {
            AdminAuthClient.deleteRole(id);
        }
        createdIds.get().clear();
    }
    @Test
    public void addRole(){
        String roleName = AdminAuthFactory.addRoleOfGetRoleName();
        String description = AdminAuthFactory.addRoleOfGetDescription();
        Response response = AdminAuthClient.addRole(roleName, description);
        response.then()
                .statusCode(200)
                .body("code", equalTo(1))
                .body("data.id", notNullValue())
                .body("data.name",equalTo(roleName))
                .body("data.description",equalTo(description));

        Long id = response.jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @Test
    public void addRoleFailure(){
        String roleName = AdminAuthFactory.addRoleFailureOfGetRoleName();
        String description = AdminAuthFactory.addRoleOfGetDescription();
        Response response = AdminAuthClient.addRole(roleName, description);
        response.then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("msg", equalTo("角色已存在"));
    }
    @Test(groups = "needs")
    public void updateRole(){
        Role role = AdminAuthFactory.updateRoleOfGetRole();
        Long id = createdIds.get().get(0);
        role.setId(id);
        AdminAuthClient.updateRole(role)
                .then().statusCode(200)
                .body("code", equalTo(1));
    }
    @Test(groups = "needs")
    public void updateRoleFailure(){
        Role role = AdminAuthFactory.updateRoleFailureOfGetRole();
        AdminAuthClient.updateRole(role)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", equalTo("角色不存在"));
    }
    @Test
    public void deleteRole(){
        String roleName = AdminAuthFactory.addRoleOfGetRoleName();
        String description = AdminAuthFactory.addRoleOfGetDescription();
        Long id = AdminAuthClient.addRole(roleName, description).jsonPath().getLong("data.id");
        AdminAuthClient.deleteRole(id)
               .then().statusCode(200)
                .body("code", equalTo(1));
    }
    @Test
    public void deleteRoleFailure(){
        Long id = AdminAuthFactory.deleteRoleFailure();
        AdminAuthClient.deleteRole(id)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", equalTo("角色不存在"));
    }
    @Test
    public void getRoles(){
        AdminAuthClient.getRoles()
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }





    @Test
    public void getPermissions(){
        AdminAuthClient.getPermissions()
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test(groups = "needs")
    public void addPermissionToRole(){
        Long roleId = createdIds.get().get(0);
        Integer permissionId = AdminAuthFactory.addPermissionToRoleOfGetPermissionId();
        AdminAuthClient.addPermissionToRole(roleId,permissionId)
                .then().statusCode(200)
                .body("code", equalTo(1));
    }
    @DataProvider(name = "addPermissionToRoleFail")
    private Object[][] addPermissionToRoleFails(){
        return new Object[][]{
                {AdminAuthFactory.addPermissionToRoleFailureByRoleId(),AdminAuthFactory.addPermissionToRoleOfGetPermissionId()},
                {AdminAuthFactory.addPermissionToRoleOfGetRoleId(),AdminAuthFactory.addPermissionToRoleFailureByPermissionId()}
        };
    }
    @Test(groups = "needs",dataProvider = "addPermissionToRoleFail")
    public void addPermissionToRoleFail(Long roleId,Integer permissionId){
        AdminAuthClient.addPermissionToRole(roleId,permissionId)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", notNullValue());
    }
    @Test(groups = "needs")
    public void addRoleToUser(){
        Long roleId = createdIds.get().get(0);
        Long userId = AdminAuthFactory.addRoleToUserOfGetUserId();
        AdminAuthClient.addRoleToUser(roleId,userId)
                .then().statusCode(200)
                .body("code", equalTo(1));
    }
    @DataProvider(name = "addRoleToUserFail")
    private Object[][] addRoleToUserFails(){
        return new Object[][]{
                {AdminAuthFactory.addRoleToUserFailureRoleId(),AdminAuthFactory.addRoleToUserOfGetUserId()},
                {AdminAuthFactory.addRoleToUserOfGetRoleId(),AdminAuthFactory.addRoleToUserFailureUserId()}
        };
    }
    @Test(groups = "needs",dataProvider = "addRoleToUserFail")
    public void addRoleToUserFail(Long roleId,Long userId){
        AdminAuthClient.addRoleToUser(roleId,userId)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", notNullValue());
    }
    @Test
    public void searchUsers(){
        String keyword = AdminAuthFactory.searchUsersOfGetKeyword();
        AdminAuthClient.searchUsers(keyword)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test(groups = "needs")
    public void removeRoleFromUser(){
        Long roleId = createdIds.get().get(0);
        Long userId = AdminAuthFactory.removeRoleFromUserOfGetUserId();
        AdminAuthClient.removeRoleFromUser(roleId,userId)
                .then().statusCode(200)
                .body("code", equalTo(1));
    }
    @Test(groups = "needs")
    public void getRolePermissions(){
        Long roleId = createdIds.get().get(0);
        AdminAuthClient.getRolePermissions(roleId)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test(groups = "needs")
    public void getRoleUsers(){
        Long roleId = createdIds.get().get(0);
        AdminAuthClient.getRoleUsers(roleId)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
}
