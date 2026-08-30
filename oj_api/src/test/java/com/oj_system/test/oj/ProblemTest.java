package com.oj_system.test.oj;

import com.oj_system.RunAs;
import com.oj_system.client.oj.ProblemClient;
import com.oj_system.pojo.UserRole;
import com.oj_system.factory.oj.ProblemFactory;
import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.test.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;


@RunAs(UserRole.ADMIN)
public class ProblemTest extends BaseTest {
    @Test
    public void list(){
        ProblemQueryDTO problemQueryDTO = ProblemFactory.list();
        ProblemClient.list(problemQueryDTO)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
    @Test
    public void getProblemInfo(){
        Integer id = ProblemFactory.getProblemInfo();
        ProblemClient.getProblemInfo(id)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data.id",equalTo(id))
                .body("data.title",notNullValue())
                .body("data.timeLimit",notNullValue())
                .body("data.memoryLimit",notNullValue())
                .body("data.stackLimit",notNullValue());
    }
    @Test
    public void getTestCases(){
        Integer pid = ProblemFactory.getTestCases();
        ProblemClient.getTestCases(pid)
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data",notNullValue());
    }
}
