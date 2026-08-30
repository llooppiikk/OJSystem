package com.oj_system.service.impl;

import com.oj_system.common.Util.MailUtil;
import com.oj_system.common.Util.RedisUtil;
import com.oj_system.config.VerifyCodeProperties;
import com.oj_system.exception.model.AuthException;
import com.oj_system.mapper.AuthMapper;
import com.oj_system.mapper.UserMapper;
import com.oj_system.pojo.dto.RegisterDTO;
import com.oj_system.pojo.entity.User;
import com.oj_system.pojo.enums.AuthErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.thymeleaf.TemplateEngine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * AuthServiceImpl 单元测试：用 Mockito 隔离真实依赖（MySQL / Redis / 邮件），
 * 覆盖 API 黑盒测试无法触达的「验证码正向」注册流程。
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private RedisUtil redisUtil;
    @Mock
    private AuthMapper authMapper;
    @Mock
    private VerifyCodeProperties verifyCodeProperties;
    @Mock
    private TemplateEngine templateEngine;
    @Mock
    private MailUtil mailUtil;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterDTO validRegister() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("new_user");
        dto.setPassword("123456");
        dto.setEmail("new@qq.com");
        dto.setEmailCode("888888");
        return dto;
    }

    @Test
    void registerShouldSucceedWhenAllValid() {
        RegisterDTO dto = validRegister();

        when(userMapper.findByEmail(dto.getEmail())).thenReturn(null);
        when(userMapper.findByUsername(dto.getUsername())).thenReturn(null);
        when(redisUtil.get("register:email-code:" + dto.getEmail())).thenReturn("888888");
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encoded_password");

        // 模拟 MyBatis @Options(useGeneratedKeys=true) 把自增主键回填到 user
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(100L);
            return null;
        }).when(userMapper).insert(any(User.class));

        authService.register(dto);

        verify(userMapper).insert(any(User.class));
        verify(userMapper).addRole(100L, 2L);
    }

    @Test
    void registerShouldThrowWhenEmailExists() {
        RegisterDTO dto = validRegister();
        when(userMapper.findByEmail(dto.getEmail())).thenReturn(new User());

        AuthException ex = assertThrows(AuthException.class, () -> authService.register(dto));

        assertEquals(AuthErrorCode.EMAIL_EXISTS.getCode(), ex.getCode());
    }

    @Test
    void registerShouldThrowWhenUsernameExists() {
        RegisterDTO dto = validRegister();
        when(userMapper.findByEmail(dto.getEmail())).thenReturn(null);
        when(userMapper.findByUsername(dto.getUsername())).thenReturn(new User());

        AuthException ex = assertThrows(AuthException.class, () -> authService.register(dto));

        assertEquals(AuthErrorCode.USERNAME_EXISTS.getCode(), ex.getCode());
    }

    @Test
    void registerShouldThrowWhenCaptchaIncorrect() {
        RegisterDTO dto = validRegister();
        when(userMapper.findByEmail(dto.getEmail())).thenReturn(null);
        when(userMapper.findByUsername(dto.getUsername())).thenReturn(null);
        when(redisUtil.get(anyString())).thenReturn(null);

        AuthException ex = assertThrows(AuthException.class, () -> authService.register(dto));

        assertEquals(AuthErrorCode.CAPTCHA_INCORRECT.getCode(), ex.getCode());
    }
}
