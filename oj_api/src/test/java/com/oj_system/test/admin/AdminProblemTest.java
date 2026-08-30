package com.oj_system.test.admin;

import com.oj_system.DbUtil;
import com.oj_system.RunAs;
import com.oj_system.client.admin.AdminProblemClient;
import com.oj_system.pojo.UserRole;
import com.oj_system.factory.admin.AdminProblemFactory;
import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.test.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

@RunAs(UserRole.ADMIN)
public class AdminProblemTest extends BaseTest {

    private final ThreadLocal<List<Long>> createdIds = ThreadLocal.withInitial(ArrayList::new);
    @BeforeMethod(groups = "needs")
    public void createProblem(){
        Problem problem = AdminProblemFactory.addProblem();
        Long id = AdminProblemClient.addProblem(problem).jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @AfterMethod
    public void clearAll(){
        for (Long id : createdIds.get()){
            DbUtil.deleteProblem(id);
        }
        createdIds.get().clear();
    }
    @Test
    public void list(){
        ProblemQueryDTO problemQueryDTO = AdminProblemFactory.listOfGetProblemQueryDTO();
        AdminProblemClient.list(problemQueryDTO)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data.total",notNullValue())
                .body("data.records",notNullValue());
    }
    @Test
    public void addProblem(){
        Problem problem = AdminProblemFactory.addProblem();
        Response response = AdminProblemClient.addProblem(problem);
        response.then()
                .statusCode(200)
                .body("code",equalTo(1))
                .body("data.problemId",equalTo(problem.getProblemId()))
                .body("data.title",equalTo(problem.getTitle()))
                .body("data.status",equalTo(problem.getStatus()));
        Long id = response.jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @DataProvider(name = "addProblemFail")
    public Object[][] addProblemFails(){
        return new Object[][]{
                {AdminProblemFactory.addProblemFailPid()},
                {AdminProblemFactory.addProblemFailTitle()}
        };
    }
    @Test(dataProvider = "addProblemFail")
    public void addProblemFail(Problem problem){
        Response response = AdminProblemClient.addProblem(problem);
        response.then()
                .statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }

    @Test(groups = "needs")
    public void update(){
        Problem problem = AdminProblemFactory.update();
        Long id = createdIds.get().get(0);
        problem.setId(id);
        AdminProblemClient.update(problem)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
    @Test(groups = "needs")
    public void updateFail(){
        Problem problem = AdminProblemFactory.updateFail();
        AdminProblemClient.update(problem)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }

    @Test
    public void delete(){
        Problem p = AdminProblemFactory.addProblem();
        Long id = AdminProblemClient.addProblem(p).jsonPath().getLong("data.id");
        createdIds.get().add(id);
        AdminProblemClient.delete(id).then().statusCode(200)
                .body("code",equalTo(1));
    }
    @Test
    public void deleteFail(){
        Long id = AdminProblemFactory.deleteFail();
        AdminProblemClient.delete(id).then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
}
