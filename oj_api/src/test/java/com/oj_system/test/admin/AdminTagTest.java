package com.oj_system.test.admin;

import com.oj_system.RunAs;
import com.oj_system.client.admin.AdminProblemClient;
import com.oj_system.pojo.UserRole;
import com.oj_system.factory.admin.AdminProblemFactory;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.test.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

@RunAs(UserRole.ADMIN)
public class AdminTagTest extends BaseTest {

    private final ThreadLocal<List<Long>> createdIds = ThreadLocal.withInitial(ArrayList::new);

    private final ThreadLocal<List<Long>> problemIds = ThreadLocal.withInitial(ArrayList::new);
    @BeforeMethod(groups = "needs")
    public void createTag(){
        String name = AdminProblemFactory.addTag();
        Long id = AdminProblemClient.addTag(name).jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @AfterMethod
    public void clearAll(){
        for (Long id : problemIds.get()){ AdminProblemClient.delete(id); }
        for (Long id : createdIds.get()){ AdminProblemClient.deleteTag(id); }
        problemIds.get().clear();
        createdIds.get().clear();
    }
    @Test(groups = "needs")
    public void addTagToProblem(){
        Problem problem = AdminProblemFactory.addProblem();
        Long pid = AdminProblemClient.addProblem(problem).jsonPath().getLong("data.id");
        problemIds.get().add(pid);
        Long tagId = createdIds.get().get(0);
        AdminProblemClient.addTagToProblem(pid,tagId)
                .then().statusCode(200)
                        .body("code",equalTo(1));
        AdminProblemClient.deleteTagFromProblem(pid,tagId);
    }
    @Test(groups = "needs")
    public void addTagToProblemFail(){
        Long pid = AdminProblemFactory.addTagToProblemFail();
        Long tagId = createdIds.get().get(0);
        AdminProblemClient.addTagToProblem(pid,tagId)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
    @Test(groups = "needs")
    public void deleteTagFromProblem(){
        Long pid = AdminProblemFactory.addTagToProblem();
        Long tagId = createdIds.get().get(0);
        problemIds.get().add(pid);
        AdminProblemClient.deleteTagFromProblem(pid,tagId)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
    @Test(groups = "needs")
    public void deleteTagFromProblemFail(){
        Long pid = AdminProblemFactory.addTagToProblemFail();
        Long tagId = createdIds.get().get(0);
        AdminProblemClient.deleteTagFromProblem(pid,tagId)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
    @Test
    public void listTags(){
        AdminProblemClient.listTags()
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test
    public void addTag(){
        String name = AdminProblemFactory.addTag();
        Response response = AdminProblemClient.addTag(name);
        response.then()
                .statusCode(200)
                .body("code",equalTo(1))
                .body("data.id",notNullValue())
                .body("data.name",equalTo(name));
        Long id = response.jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @Test
    public void deleteTag(){
        String name = AdminProblemFactory.addTag();
        Long id = AdminProblemClient.addTag(name).jsonPath().getLong("data.id");
        AdminProblemClient.deleteTag(id)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
}
