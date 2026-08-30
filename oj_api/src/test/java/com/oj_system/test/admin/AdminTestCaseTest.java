package com.oj_system.test.admin;

import com.oj_system.RunAs;
import com.oj_system.client.admin.AdminProblemClient;
import com.oj_system.pojo.UserRole;
import com.oj_system.factory.admin.AdminProblemFactory;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.TestCase;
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
public class AdminTestCaseTest extends BaseTest {

    private final ThreadLocal<List<Long>> createdIds = ThreadLocal.withInitial(ArrayList::new);
    private final ThreadLocal<List<Long>> createdCaseIds = ThreadLocal.withInitial(ArrayList::new);
    @BeforeMethod(groups = "needs")
    public void createProblem(){
        Problem problem = AdminProblemFactory.addProblem();
        TestCase testCase = AdminProblemFactory.addTestCase();
        Long pid = AdminProblemClient.addProblem(problem).jsonPath().getLong("data.id");
        testCase.setPid(pid);
        Long caseId = AdminProblemClient.addTestCase(testCase).jsonPath().getLong("data.id");
        createdIds.get().add(pid);
        createdCaseIds.get().add(caseId);
    }
    @AfterMethod
    public void clearAll(){
        for (Long id : createdCaseIds.get()){
            AdminProblemClient.deleteTestCase(id);
        }
        for (Long id : createdIds.get()){
            AdminProblemClient.delete(id);
        }
        createdCaseIds.get().clear();
        createdIds.get().clear();
    }
    @Test
    public void addTestCase(){
        Problem problem = AdminProblemFactory.addProblem();
        TestCase testCase = AdminProblemFactory.addTestCase();
        Long pid = AdminProblemClient.addProblem(problem).jsonPath().getLong("data.id");
        testCase.setPid(pid);
        Response response = AdminProblemClient.addTestCase(testCase);
        response.then()
                .statusCode(200)
                .body("code",equalTo(1))
                .body("data.input",equalTo(testCase.getInput()))
                .body("data.output",equalTo(testCase.getOutput()))
                .body("data.isSample",equalTo(testCase.getIsSample()));
        Long caseId = response.jsonPath().getLong("data.id");
        createdCaseIds.get().add(caseId);
        createdIds.get().add(pid);
    }
    @DataProvider(name = "addTestCaseFail")
    public Object[][] addTestCaseFails(){
        return new Object[][]{
                {AdminProblemFactory.addTestCaseFailPid()},
                {AdminProblemFactory.addTestCaseFailInput()},
                {AdminProblemFactory.addTestCaseFailOutput()}
        };
    }
    @Test(dataProvider = "addTestCaseFail")
    public void addTestCaseFail(TestCase testCase){
        Response response = AdminProblemClient.addTestCase(testCase);
        response.then()
                .statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
    @Test(groups = "needs")
    public void deleteTestCase(){
        TestCase testCase = AdminProblemFactory.addTestCase();
        testCase.setPid(createdIds.get().get(0));
        Long id = AdminProblemClient.addTestCase(testCase).jsonPath().getLong("data.id");
        AdminProblemClient.deleteTestCase(id)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
    @Test
    public void deleteTestCaseFail(){
        Long id = AdminProblemFactory.deleteTestCaseFail();
        AdminProblemClient.deleteTestCase(id)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
}
