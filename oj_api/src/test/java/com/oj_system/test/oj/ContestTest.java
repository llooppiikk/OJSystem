package com.oj_system.test.oj;

import com.oj_system.DbUtil;
import com.oj_system.RunAs;
import com.oj_system.client.oj.ContestClient;
import com.oj_system.factory.oj.ContestFactory;
import com.oj_system.pojo.UserRole;
import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.test.BaseTest;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;


@RunAs(UserRole.STUDENT)
public class ContestTest extends BaseTest {


    @Test
    public void getContest() {
        Integer pageNum = ContestFactory.getContestOfGetPageNum();
        Integer pageSize = ContestFactory.getContestOfGetPageSize();
        String keyword = ContestFactory.getContestOfGetKeyword();
        Integer contestStatus = ContestFactory.getContestOfGetContestStatus();
        Integer type = ContestFactory.getContestOfGetType();
        ContestClient.getContest(pageNum, pageSize, keyword, contestStatus, type)
                .then().statusCode(200)
                .body("code", equalTo(1))
                .body("data.total", notNullValue())
                .body("data.records", notNullValue());
    }

    @Test
    public void getContestDetail() {
        Long id = ContestFactory.existContestId();
        ContestClient.getContestDetail(id)
                .then().statusCode(200)
                .body("code", equalTo(1))
                .body("data.id", equalTo(id.intValue()))
                .body("data.title", notNullValue());
    }

    @Test
    public void getContestDetailFail() {
        Long id = ContestFactory.notExistContestId();
        ContestClient.getContestDetail(id)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", notNullValue());
    }

    @Test
    public void registerContest() {
        Long contestId = ContestFactory.existContestId();
        // 报名前清理历史报名记录，保证用例可重复执行
        DbUtil.deleteContestRegistration(contestId, UserRole.STUDENT.getUsername());
        // 首次报名：成功
        ContestClient.registerContest(contestId)
                .then().statusCode(200).body("code", equalTo(1));
        // 重复报名：失败
        ContestClient.registerContest(contestId)
                .then().statusCode(200).body("code", equalTo(0));
    }

    @Test
    public void getContestProblems() {
        Long contestId = ContestFactory.existContestId();
        ContestClient.getContestProblems(contestId)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }

    @Test
    public void getContestProblemsFail() {
        Long contestId = ContestFactory.notExistContestId();
        ContestClient.getContestProblems(contestId)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", notNullValue());
    }

    @Test
    public void submitInContest() {
        Long contestId = ContestFactory.submitInContestOfGetContestId();
        // 确保已报名（幂等：已报名时重复报名返回 code=0，忽略即可），消除对 registerContest 执行顺序的依赖
        ContestClient.registerContest(contestId);
        JudgeDTO dto = ContestFactory.submitInContestOfGetJudgeDTO();
        ContestClient.submitInContest(contestId, dto)
                .then().statusCode(200)
                .body("code", equalTo(1))
                .body("data",notNullValue());
    }

    @DataProvider(name = "submitInContestFail")
    public Object[][] submitInContestFails() {
        return new Object[][]{
                {ContestFactory.notExistContestId(), ContestFactory.submitInContestOfGetJudgeDTO()},
                {ContestFactory.existContestId(), ContestFactory.submitInContestFailJudgeDTO()}
        };
    }

    @Test(dataProvider = "submitInContestFail")
    public void submitInContestFail(Long contestId, JudgeDTO dto) {
        ContestClient.submitInContest(contestId, dto)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", notNullValue());
    }

    @Test
    public void getRanking() {
        Long contestId = ContestFactory.existContestId();
        ContestClient.getRanking(contestId)
                .then().statusCode(200)
                .body("code", equalTo(1))
                .body("data",notNullValue());
    }

    @Test
    public void getRankingFail() {
        Long contestId = ContestFactory.notExistContestId();
        ContestClient.getRanking(contestId)
                .then().statusCode(200)
                .body("code", equalTo(0))
                .body("msg", notNullValue());
    }
    @Test
    public void getMyRemainingTime() {
        Long contestId = ContestFactory.existContestId();
        ContestClient.getMyRemainingTime(contestId)
                .then().statusCode(200)
                .body("code", equalTo(1))
                .body("data", notNullValue());
    }

    @AfterClass
    public void cleanupRegistration() {
        // 测试类结束后清理报名记录，恢复数据库初始状态，便于下次运行
        DbUtil.deleteContestRegistration(ContestFactory.existContestId(), UserRole.STUDENT.getUsername());
    }
}
