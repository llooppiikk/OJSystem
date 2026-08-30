package com.oj_system.factory.oj;

import com.oj_system.pojo.UserRole;
import com.oj_system.pojo.dto.LoginDTO;
import com.oj_system.pojo.dto.RegisterDTO;
import com.oj_system.pojo.dto.UpdatePasswordDTO;

/**
 * Auth 只提供「安全负向」用例数据；验证码类接口的正向依赖真实邮件，属于 service 层 mock 测试范围。
 */
public class AuthFactory {

    private static final String PASSWORD = "123456";

    public static LoginDTO loginWithWrongPassword() {
        LoginDTO dto = new LoginDTO();
        dto.setIdentification(UserRole.STUDENT.getUsername());
        dto.setPassword("wrong_password");
        return dto;
    }

    public static LoginDTO loginWithNonExistentUser() {
        LoginDTO dto = new LoginDTO();
        dto.setIdentification("no_such_user_" + System.currentTimeMillis());
        dto.setPassword(PASSWORD);
        return dto;
    }

    public static RegisterDTO registerWithExistingUsername() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername(UserRole.STUDENT.getUsername());
        dto.setPassword(PASSWORD);
        dto.setEmail("unused_" + System.currentTimeMillis() + "@qq.com");
        dto.setEmailCode("000000");
        return dto;
    }

    public static RegisterDTO registerWithWrongCode() {
        String suffix = String.valueOf(System.currentTimeMillis());
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("user_" + suffix);
        dto.setPassword(PASSWORD);
        dto.setEmail(suffix + "@qq.com");
        dto.setEmailCode("000000");
        return dto;
    }

    public static UpdatePasswordDTO updatePswWithWrongOldPassword() {
        return UpdatePasswordDTO.builder()
                .oldPassword("wrong_old_password")
                .newPassword("new_password_123")
                .build();
    }

    // ---------- register 校验层负向（被 @Validated 拦截，返回 200 + code=0，不走到验证码） ----------

    private static RegisterDTO validRegister() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("valid_user");
        dto.setPassword("123456");
        dto.setEmail("valid@qq.com");
        dto.setEmailCode("000000");
        return dto;
    }

    public static RegisterDTO registerWithEmptyUsername() {
        RegisterDTO dto = validRegister();
        dto.setUsername("");
        return dto;
    }

    public static RegisterDTO registerWithShortUsername() {
        RegisterDTO dto = validRegister();
        dto.setUsername("ab");
        return dto;
    }

    public static RegisterDTO registerWithLongUsername() {
        RegisterDTO dto = validRegister();
        dto.setUsername("a".repeat(33));
        return dto;
    }

    public static RegisterDTO registerWithEmptyPassword() {
        RegisterDTO dto = validRegister();
        dto.setPassword("");
        return dto;
    }

    public static RegisterDTO registerWithShortPassword() {
        RegisterDTO dto = validRegister();
        dto.setPassword("12345");
        return dto;
    }

    public static RegisterDTO registerWithLongPassword() {
        RegisterDTO dto = validRegister();
        dto.setPassword("a".repeat(65));
        return dto;
    }

    public static RegisterDTO registerWithEmptyEmail() {
        RegisterDTO dto = validRegister();
        dto.setEmail("");
        return dto;
    }

    public static RegisterDTO registerWithInvalidEmail() {
        RegisterDTO dto = validRegister();
        dto.setEmail("notanemail");
        return dto;
    }

    public static RegisterDTO registerWithEmptyEmailCode() {
        RegisterDTO dto = validRegister();
        dto.setEmailCode("");
        return dto;
    }
}
