package com.oj_system.test.admin;

import com.oj_system.RunAs;
import com.oj_system.client.admin.AdminContestClient;
import com.oj_system.factory.admin.AdminAuthFactory;
import com.oj_system.factory.admin.AdminContestFactory;
import com.oj_system.pojo.UserRole;
import com.oj_system.pojo.dto.ContestDTO;
import com.oj_system.test.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

@RunAs(UserRole.ADMIN)
public class AdminContestTest extends BaseTest {
    private final ThreadLocal<List<Long>> createdIds = ThreadLocal.withInitial(ArrayList::new);
    @BeforeMethod(groups = "needs")
    public void addContest(){
        ContestDTO contestDTO = AdminContestFactory.createContestOfGetContestDTO();
        Long id = AdminContestClient.createContest(contestDTO).jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @AfterMethod
    public void cleanAll(){
        for (Long id : createdIds.get()) {
            AdminContestClient.deleteContest(id);
        }
        createdIds.get().clear();
    }
    @Test
    public void createContest(){
        ContestDTO contestDTO = AdminContestFactory.createContestOfGetContestDTO();
        Response response = AdminContestClient.createContest(contestDTO);
        response.then()
                .statusCode(200)
                .body("code",equalTo(1))
                .body("data.id",notNullValue())
                .body("data.title",equalTo(contestDTO.getTitle()))
                .body("data.visible",equalTo(contestDTO.getVisible()))
                .body("data.type",equalTo(contestDTO.getType()));
        Long id = response.jsonPath().getLong("data.id");
        createdIds.get().add(id);
    }
    @DataProvider(name = "createContestFail")
    public Object[][] createContestFails(){
        return new Object[][]{
                {AdminContestFactory.createContestOfGetContestDTOFailTitle()},
                {AdminContestFactory.createContestOfGetContestDTOFailStart()},
                {AdminContestFactory.createContestOfGetContestDTOFailDuration()}
        };
    }
    @Test(dataProvider = "createContestFail")
    public void createContestFail(ContestDTO contestDTO){
        Response response = AdminContestClient.createContest(contestDTO);
        response.then()
                .statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
    @Test
    //TODO 按角色分别获取
    public void getContest(){
        Integer pageNum = AdminContestFactory.getContestOfGetPageNum();
        Integer pageSize = AdminContestFactory.getContestOfGetPageSize();
        String keyWord = AdminContestFactory.getContestOfGetKeyword();
        AdminContestClient.getContest(pageNum,pageSize,keyWord)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data.total",notNullValue())
                .body("data.records",notNullValue());
    }
    @Test
    @RunAs(UserRole.TEACHER)
    public void getContestAsTeacher() {
        Integer pageNum = AdminContestFactory.getContestOfGetPageNum();
        Integer pageSize = AdminContestFactory.getContestOfGetPageSize();
        AdminContestClient.getContest(pageNum, pageSize, null)
                .then().statusCode(200)
                .body("code", equalTo(1))
                .body("data.records", notNullValue());
    }
    @Test(groups = "needs")
    public void updateContest(){
        ContestDTO contestDTO = AdminContestFactory.updateContestOfGetUpdateContest();
        Long id = createdIds.get().get(0);
        contestDTO.setId(id);
        AdminContestClient.updateContest(contestDTO)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
    @Test(groups = "needs")
    public void updateContestFail(){
        ContestDTO contestDTO = AdminContestFactory.updateContestOfGetUpdateContestFail();
        AdminContestClient.updateContest(contestDTO)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",equalTo("比赛不存在"));
    }
    @Test(groups = "needs")
    public void deleteContest(){
        Long id = createdIds.get().get(0);
        AdminContestClient.deleteContest(id)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
    @Test(groups = "needs")
    public void deleteContestFail(){
        Long id = AdminContestFactory.deleteContestFail();
        AdminContestClient.deleteContest(id)
                .then().statusCode(200)
                .body("code",equalTo(0));
    }
    @Test(groups = "needs")
    public void addProblemToContest(){
        Long contestId = createdIds.get().get(0);
        Long pid = AdminContestFactory.addProblemToContestOfGetPid();
        String displayId = AdminContestFactory.addProblemToContestOfGetDisplayId();
        AdminContestClient.addProblemToContest(contestId,pid,displayId)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
    @DataProvider(name = "addProblemToContestFail")
    private Object[][] addProblemToContestFails(){
        return new Object[][]{
                {AdminContestFactory.addProblemToContestFailContestId(),AdminContestFactory.addProblemToContestOfGetPid()},
                {AdminContestFactory.addProblemToContestContestId(),AdminContestFactory.addProblemToContestFailPId()}
        };
    }
    @Test(dataProvider = "addProblemToContestFail")
    public void addProblemToContestFail(Long contestId,Long pid){
        String displayId = AdminContestFactory.addProblemToContestOfGetDisplayId();
        AdminContestClient.addProblemToContest(contestId,pid,displayId)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",notNullValue());
    }
    @Test
    public void addProblemToContestFailTime(){
        ContestDTO contestDTO = AdminContestFactory.createContestOfGetContestDTO();
        contestDTO.setStartTime(Instant.parse("2026-08-29T10:00:00Z"));
        Long contestId = AdminContestClient.createContest(contestDTO).jsonPath().getLong("data.id");
        createdIds.get().add(contestId);
        Long pid = AdminContestFactory.addProblemToContestOfGetPid();
        String displayId = AdminContestFactory.addProblemToContestOfGetDisplayId();
        AdminContestClient.addProblemToContest(contestId,pid,displayId)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",equalTo("比赛已经开始或结束，不能添加题目"));
    }
    @Test(groups = "needs")
    public void removeProblemFromContest(){
        Long contestId = createdIds.get().get(0);
        Integer pid = AdminContestFactory.removeProblemFromContestOfGetPid();
        AdminContestClient.removeProblemFromContest(contestId,pid)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
}
