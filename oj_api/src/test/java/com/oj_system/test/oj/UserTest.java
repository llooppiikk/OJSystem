package com.oj_system.test.oj;

import com.oj_system.RunAs;
import com.oj_system.client.oj.UserClient;
import com.oj_system.pojo.UserRole;
import com.oj_system.factory.oj.UserFactory;
import com.oj_system.pojo.dto.UpdateEmailDTO;
import com.oj_system.test.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

@RunAs(UserRole.STUDENT)
public class UserTest extends BaseTest {
    @Test
    public void findUserInfo(){
        UserClient.findUserInfo()
                .then().statusCode(200)
                .body("code",equalTo(1))
                .body("data.id",notNullValue())
                .body("data.username",notNullValue())
                .body("data.email",notNullValue())
                .body("data.roles",notNullValue())
                .body("data.permissions",notNullValue());
    }
    @Test
    public void updateEmailWithInvalidCode(){
        // 负向用例：空验证码应返回业务错误 code=0，而非 500（曾因 VerificationCodeException 未被全局处理而 500）
        UpdateEmailDTO updateEmailDTO = UserFactory.updateEmail();
        UserClient.updateEmail(updateEmailDTO)
                .then().statusCode(200)
                .body("code",equalTo(0))
                .body("msg",equalTo("验证码过期或错误"));
    }
    @Test
    public void updateAvater(){
        String avatarUrl = UserFactory.updateAvater();
        UserClient.updateAvater(avatarUrl)
                .then().statusCode(200)
                .body("code",equalTo(1));
    }
}
