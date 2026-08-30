package com.oj_system.test.oj;

import com.oj_system.RunAs;
import com.oj_system.client.oj.AuthClient;
import com.oj_system.factory.oj.AuthFactory;
import com.oj_system.pojo.dto.LoginDTO;
import com.oj_system.pojo.dto.RegisterDTO;
import com.oj_system.pojo.dto.UpdatePasswordDTO;
import com.oj_system.test.BaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.oj_system.pojo.UserRole.STUDENT;
import static org.hamcrest.core.IsEqual.equalTo;

public class AuthTest extends BaseTest {

    @Test
    public void loginWithWrongPassword() {
        LoginDTO dto = AuthFactory.loginWithWrongPassword();
        AuthClient.login(dto)
                .then()
                .statusCode(401)
                .body("code", equalTo(0));
    }

    @Test
    public void loginWithNonExistentUser() {
        LoginDTO dto = AuthFactory.loginWithNonExistentUser();
        AuthClient.login(dto)
                .then()
                .statusCode(401)
                .body("code", equalTo(0));
    }

    @Test
    public void registerWithExistingUsername() {
        RegisterDTO dto = AuthFactory.registerWithExistingUsername();
        AuthClient.register(dto)
                .then()
                .statusCode(401)
                .body("code", equalTo(0));
    }

    @Test
    public void registerWithWrongCode() {
        RegisterDTO dto = AuthFactory.registerWithWrongCode();
        AuthClient.register(dto)
                .then()
                .statusCode(401)
                .body("code", equalTo(0));
    }

    @Test
    @RunAs(STUDENT)
    public void updatePswWithWrongOldPassword() {
        UpdatePasswordDTO dto = AuthFactory.updatePswWithWrongOldPassword();
        // updatePsw 抛 BizException → HTTP 200 + code=0；login/register 抛 AuthException → HTTP 401
        AuthClient.updatePsw(dto)
                .then()
                .statusCode(200)
                .body("code", equalTo(0));
    }

    @DataProvider(name = "registerValidationNegatives")
    public Object[][] registerValidationNegatives() {
        return new Object[][]{
                {AuthFactory.registerWithEmptyUsername()},
                {AuthFactory.registerWithShortUsername()},
                {AuthFactory.registerWithLongUsername()},
                {AuthFactory.registerWithEmptyPassword()},
                {AuthFactory.registerWithShortPassword()},
                {AuthFactory.registerWithLongPassword()},
                {AuthFactory.registerWithEmptyEmail()},
                {AuthFactory.registerWithInvalidEmail()},
                {AuthFactory.registerWithEmptyEmailCode()},
        };
    }

    @Test(dataProvider = "registerValidationNegatives")
    public void registerValidationNegative(RegisterDTO dto) {
        AuthClient.register(dto)
                .then()
                .statusCode(200)
                .body("code", equalTo(0));
    }
}
