package com.oj_system.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.oj_system.common.Util.JwtUtil;
import com.oj_system.common.Util.MailUtil;
import com.oj_system.common.Util.RedisUtil;
import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.config.VerifyCodeProperties;
import com.oj_system.exception.model.AuthException;
import com.oj_system.exception.model.BizException;
import com.oj_system.mapper.AuthMapper;
import com.oj_system.mapper.UserMapper;
import com.oj_system.pojo.dto.*;
import com.oj_system.pojo.entity.Permission;
import com.oj_system.pojo.entity.Role;
import com.oj_system.pojo.entity.User;
import com.oj_system.pojo.enums.EmailCodeBusinessType;
import com.oj_system.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.oj_system.common.constant.ExceptionMsgConstants.*;
import static com.oj_system.common.constant.RedisKeyConstants.*;
import static com.oj_system.pojo.enums.AuthErrorCode.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    private final RedisUtil redisUtil;

    private final AuthMapper authMapper;

    private final VerifyCodeProperties verifyCodeProperties;

    private final TemplateEngine templateEngine;

    private final MailUtil mailUtil;

    private final PasswordEncoder passwordEncoder;
    /**
     * 更新用户的密码
     * @param updatePasswordDTO
     * @param token
     */
    public void updatePsw(UpdatePasswordDTO updatePasswordDTO, String token) {
        String oldPassword = updatePasswordDTO.getOldPassword();
        String newPassword = updatePasswordDTO.getNewPassword();
        // 判断原密码是否正确
        Long userId = ThreadLocalUtil.getCurrentId();
        User user = userMapper.findById(userId);
        // 判断密码是否正确
        if(!passwordEncoder.matches(oldPassword, user.getPassword())){
            throw new BizException(ORIGINAL_PASSWORD_INCORRECT);
        }
        
        // 将当前 Token 加入黑名单（强制登出）
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            try {
                boolean isValid = JwtUtil.verifyToken(jwt);
                if (isValid) {
                    // 从 Redis 获取用户 Token 的剩余有效期
                    String userTokenKey = "user_token:" + userId;
                    Long ttl = redisUtil.getExpire(userTokenKey);
                    if (ttl != null && ttl > 0) {
                        redisUtil.set("blacklist:" + jwt, "1", ttl, TimeUnit.SECONDS);
                        log.info("用户 {} 修改密码，旧 Token 已失效", userId);
                    }
                }
            } catch (Exception e) {
                log.error("处理 Token 失败", e);
            }
        }
        
        userMapper.updatePsw(userId, passwordEncoder.encode(newPassword));
    }

    /**
     * 注册
     * @param registerDTO
     */
    public void register(RegisterDTO registerDTO) {
    //判断邮箱是否注册
    User user = userMapper.findByEmail(registerDTO.getEmail());
    if(user != null){
        throw new AuthException(EMAIL_EXISTS);
    }
    //判断用户名是否注册
    user = userMapper.findByUsername(registerDTO.getUsername());
    if(user != null){
        throw new AuthException(USERNAME_EXISTS);
    }

    //判断验证码是否正确
    String key = REGISTER_EMAIL_CODE + registerDTO.getEmail();
    String storeCode = redisUtil.get(key);
    if(storeCode == null || !storeCode.equals(registerDTO.getEmailCode())){
        throw new AuthException(CAPTCHA_INCORRECT);
    }

    user = new User();
        BeanUtils.copyProperties(registerDTO,user);//拷贝属性
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        userMapper.insert(user);
        userMapper.addRole(user.getId(), 2L); // 默认分配学生角色
    }

    /**
     * 通过密码登录
     * @param loginDTO
     * @return
     */

    public String login(LoginDTO loginDTO) {
        String identification = loginDTO.getIdentification();

        // 根据用户输入的用户名或邮箱或手机号查找用户
        User user = userMapper.findByUsername(identification);
        if(user == null){
            user = userMapper.findByPhoneNumber(identification);
        }
        if(user == null){
            user = userMapper.findByEmail(identification);
        }
        if(user == null || !passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())){
            throw new AuthException(PASSWORD_INCORRECT);
        }

        // 检查是否有旧 Token，如果有则加入黑名单（踢掉旧设备）
        String oldTokenKey = "user_token:" + user.getId();
        String oldToken = redisUtil.get(oldTokenKey);
        if (oldToken != null) {
            try {
                // 直接解析 Token 获取过期时间，不依赖 claims
                boolean isValid = JwtUtil.verifyToken(oldToken);
                if (isValid) {
                    // Token 有效，加入黑名单（剩余有效期从 Redis TTL 获取）
                    Long ttl = redisUtil.getExpire(oldTokenKey);
                    if (ttl != null && ttl > 0) {
                        redisUtil.set("blacklist:" + oldToken, "1", ttl, TimeUnit.SECONDS);
                        log.info("用户 {} 新登录，旧 Token 已加入黑名单", user.getId());
                    }
                }
            } catch (Exception e) {
                log.error("处理旧 Token 失败", e);
            }
        }

        // 生成新 Token
        Map<String,Object> claims = new HashMap<>();
        claims.put("id",user.getId());
        claims.put("username",user.getUsername());
        String newToken = JwtUtil.genToken(claims);
        
        // 存储新 Token（用于下次登录时检查）
        redisUtil.set(oldTokenKey, newToken, 7, TimeUnit.DAYS);
        
        return newToken;
    }

    /**
     * 通过邮箱验证码登录
     * @param loginByEmailDTO
     * @return
     */

    public String loginByEmail(LoginByEmailDTO loginByEmailDTO) {
        String email = loginByEmailDTO.getEmail();
        String emailCode = loginByEmailDTO.getEmailCode();
        User user = userMapper.findByEmail(email);
        // 判断邮箱和验证码是否正确
        if(user == null){
            throw new AuthException(USER_NOT_FOUND);
        }
        // 生成token
        String key = LOGIN_EMAIL_CODE + email;
        String storeCode = redisUtil.get(key);
        if(storeCode == null||!storeCode.equals(emailCode)){
            throw new AuthException(CAPTCHA_INCORRECT);
        }

        // 检查是否有旧 Token，如果有则加入黑名单（踢掉旧设备）
        String oldTokenKey = "user_token:" + user.getId();
        String oldToken = redisUtil.get(oldTokenKey);
        if (oldToken != null) {
            try {
                // 直接解析 Token 获取过期时间，不依赖 claims
                boolean isValid = JwtUtil.verifyToken(oldToken);
                if (isValid) {
                    // Token 有效，加入黑名单（剩余有效期从 Redis TTL 获取）
                    Long ttl = redisUtil.getExpire(oldTokenKey);
                    if (ttl != null && ttl > 0) {
                        redisUtil.set("blacklist:" + oldToken, "1", ttl, TimeUnit.SECONDS);
                        log.info("用户 {} 邮箱登录，旧 Token 已加入黑名单", user.getId());
                    }
                }
            } catch (Exception e) {
                log.error("处理旧 Token 失败", e);
            }
        }

        // 生成新 Token
        Map<String,Object> claims = new HashMap<>();
        claims.put("id",user.getId());
        claims.put("username",user.getUsername());
        String newToken = JwtUtil.genToken(claims);
        
        // 存储新 Token
        redisUtil.set(oldTokenKey, newToken, 7, TimeUnit.DAYS);
        
        return newToken;
    }

    /**
     * 忘记密码：通过邮箱验证码修改密码
     * @param updatePasswordByEmailDTO
     */
    public void updatePswByEmail(UpdatePasswordByEmailDTO updatePasswordByEmailDTO) {
        String email = updatePasswordByEmailDTO.getEmail();
        String code = updatePasswordByEmailDTO.getEmailCode();
        // 判断用户是否存在
        User user = userMapper.findByEmail(email);
        if(user == null){
            throw new AuthException(USER_NOT_FOUND);
        }

        String key = RESET_PASSWORD_EMAIL_CODE + email;
        String storeCode = redisUtil.get(key);
        if(storeCode == null || !storeCode.equals(code)){
            throw new AuthException(CAPTCHA_INCORRECT);
        }

        String newPassword = updatePasswordByEmailDTO.getNewPassword();
        userMapper.updatePsw(user.getId(), passwordEncoder.encode(newPassword));
        
        log.info("用户 {} 通过邮箱重置密码成功", user.getId());
    }

    /**
     * 添加角色
     * @param roleName
     * @param description
     */
    public Role addRole(String roleName, String description) {
        Role role = authMapper.getRoleByName(roleName);
        if(role != null){
            throw new BizException(ROLE_EXISTS);
        }
        role = Role.builder()
                .name(roleName)
                .description(description)
                .build();
        authMapper.addRole(role);
        return role;
    }

    /**
     * 更新角色信息
     * @param role
     */
    public void updateRole(Role role) {
        // 验证角色是否存在
        Role existingRole = authMapper.getRoleById(role.getId());
        if (existingRole == null) {
            throw new BizException("角色不存在");
        }
        
        try {
            authMapper.updateRole(role);
            log.info("角色更新成功: id={}", role.getId());
        } catch (Exception e) {
            log.error("更新角色失败", e);
            throw new BizException("更新角色失败");
        }
    }

    /**
     * 删除角色
     * @param id
     */
    public void deleteRole(Long id) {
        // 验证角色是否存在
        Role existingRole = authMapper.getRoleById(id);
        if (existingRole == null) {
            throw new BizException("角色不存在");
        }
        
        authMapper.deleteRole(id);
        log.info("角色删除成功: id={}", id);
    }

    /**
     * 获取所有角色
     * @return
     */
    public List<Role> getRoles() {
        return authMapper.getRoles();
    }

    /**
     * 添加权限到角色
     * @param roleId
     * @param permissionId
     */
    public void addPermissionToRole(Long roleId, Integer permissionId) {
        // 验证角色和权限是否存在
        Role role = authMapper.getRoleById(roleId);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        
        Permission permission = authMapper.getPermissionById(permissionId);
        if (permission == null) {
            throw new BizException("权限不存在");
        }
        
        try {
            authMapper.addPermissionToRole(roleId, permissionId);
            log.info("添加权限到角色成功: roleId={}, permissionId={}", roleId, permissionId);
        } catch (DuplicateKeyException e) {
            throw new BizException("该权限已存在");
        } catch (Exception e) {
            log.error("添加权限失败", e);
            throw new BizException("添加权限失败");
        }
    }

    /**
     * 添加角色到用户
     * @param roleId
     * @param userId
     */
    public void addRoleToUser(Long roleId, Long userId) {
        // 验证角色和用户是否存在
        Role role = authMapper.getRoleById(roleId);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        
        try {
            authMapper.addRoleToUser(roleId, userId);
            log.info("添加角色到用户成功: roleId={}, userId={}", roleId, userId);
        } catch (DuplicateKeyException e) {
            throw new BizException("该用户已有此角色");
        } catch (Exception e) {
            log.error("添加角色失败", e);
            throw new BizException("添加角色失败");
        }
    }

    /**
     * 从用户移除角色
     */
    public void removeRoleFromUser(Long roleId, Long userId) {
        authMapper.removeRoleFromUser(roleId, userId);
        log.info("从用户移除角色成功: roleId={}, userId={}", roleId, userId);
    }

    /**
     * 获取角色的已有权限
     */
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        return authMapper.getPermissionsByRoleId(roleId);
    }

    /**
     * 获取权限列表
     * @return
     */
    public List<Permission> getPermissions() {
        return authMapper.getAllPermissions();
    }

    /**
     * 发送邮箱验证码
     * @param sendCodeDTO
     */
    public void sendEmailCode(SendCodeDTO sendCodeDTO) {
        if(!EmailCodeBusinessType.isValid(sendCodeDTO.getBusinessType())){
            throw new BizException(INVALID_BUSINESS_TYPE);
        }

        String code = RandomUtil.randomNumbers(verifyCodeProperties.getLength());

        Context context = new Context();
        context.setVariable("code", code);
        context.setVariable("appName", "OJCoder");
        context.setVariable("expire", verifyCodeProperties.getExpire());

        //根据业务类型获取模板名称
        String templateName = switch (EmailCodeBusinessType.fromCode(sendCodeDTO.getBusinessType())) {
            case REGISTER -> "email/register-code.html";
            case LOGIN -> "email/login-code.html";
            case RESET_PASSWORD -> "email/reset-password-code.html";
            case CHANGE_EMAIL -> "email/change-email-code.html";
        };

        String htmlContent = templateEngine.process(templateName, context);

        try {
            mailUtil.sendHtmlMail(sendCodeDTO.getEmail(), "【OJCoder】您的验证码", htmlContent);
        } catch (Exception e) {
            throw new BizException(EMAIL_SEND_FAIL);
        }

        // 使用常量，避免硬编码
        String key = switch (EmailCodeBusinessType.fromCode(sendCodeDTO.getBusinessType())) {
            case REGISTER -> REGISTER_EMAIL_CODE;
            case LOGIN -> LOGIN_EMAIL_CODE;
            case RESET_PASSWORD -> RESET_PASSWORD_EMAIL_CODE;
            case CHANGE_EMAIL -> CHANGE_EMAIL_CODE;
        } + sendCodeDTO.getEmail();
        redisUtil.set(key, code, verifyCodeProperties.getExpire(), TimeUnit.MINUTES);
    }

    /**
     * 登出
     * @param token
     */
    public void logout(String token) {
        Long userId = ThreadLocalUtil.getCurrentId();
        
        // 提取 token（去掉 Bearer 前缀）
        String jwt = token.startsWith("Bearer ") ? token.substring(7) : token;
        
        try {
            // 验证 Token 是否有效
            boolean isValid = JwtUtil.verifyToken(jwt);
            if (isValid) {
                // 从 Redis 获取用户 Token 的剩余有效期
                String userTokenKey = "user_token:" + userId;
                Long ttl = redisUtil.getExpire(userTokenKey);
                if (ttl != null && ttl > 0) {
                    // 将 token 加入黑名单
                    redisUtil.set("blacklist:" + jwt, "1", ttl, TimeUnit.SECONDS);
                    log.info("用户 {} 登出，Token 已加入黑名单，剩余有效期: {} 秒", userId, ttl);
                } else {
                    log.info("用户 {} 登出，Token 已自然过期", userId);
                }
                
                // 清除用户 Token 记录
                redisUtil.delete(userTokenKey);
            }
        } catch (Exception e) {
            log.error("登出时处理 Token 失败", e);
        }
    }
}
