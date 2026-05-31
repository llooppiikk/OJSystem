package com.oj_system.service.impl;

import com.oj_system.common.Util.RedisUtil;
import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.exception.model.BizException;
import com.oj_system.pojo.dto.UpdateEmailDTO;
import com.oj_system.pojo.dto.UserInfoDTO;
import com.oj_system.pojo.entity.Permission;
import com.oj_system.pojo.entity.Role;
import com.oj_system.pojo.entity.User;
import com.oj_system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import com.oj_system.mapper.UserMapper;
import com.oj_system.exception.model.VerificationCodeException;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    UserMapper userMapper;

    @Autowired
    RedisUtil redisUtil;

    /**
     * 根据用户id查询用户
     * @param userId
     * @return
     */
    @Override
    public User findUserById(Long userId) {
        return userMapper.findById(userId);
    }

    /**
     * 根据用户名查询用户
     * @param username
     * @return
     */
    @Override
    public User findUserByName(String username) {
        return userMapper.findByUsername(username);
    }

    /**
     * 获取用户信息
     * @return
     */
    @Override
    public UserInfoDTO findUserInfo() {
        Long userId = ThreadLocalUtil.getCurrentId();
        User user = userMapper.findById(userId);
        UserInfoDTO userInfoDTO = new UserInfoDTO();
        BeanUtils.copyProperties(user,userInfoDTO);

        // 获取用户角色和权限
        List<Role> roles = userMapper.getUserRolesById(userId);
        List<Permission> permissions = userMapper.findPermissionsByRoles(roles);
        userInfoDTO.setRoles(roles.stream().map(Role::getName).toList());
        userInfoDTO.setPermissions(permissions.stream().map(Permission::getName).toList());

        return userInfoDTO;
    }

    /**
     * 更新用户邮箱
     * @param updateEmailDTO
     */
    @Override
    public void updateEmail(UpdateEmailDTO updateEmailDTO) {
        String newEmail = updateEmailDTO.getNewEmail();
        String code = updateEmailDTO.getEmailVerificationCode();
        String key = "change-email:email-code:" + newEmail;
        String storeCode = redisUtil.get(key);
        
        if (storeCode == null || !storeCode.equals(code)) {
            throw new VerificationCodeException();
        }
        
        try {
            User user = new User();
            Long userId = ThreadLocalUtil.getCurrentId();
            user.setId(userId);
            user.setEmail(newEmail);
            userMapper.update(user);
            log.info("用户邮箱更新成功: userId={}, newEmail={}", userId, newEmail);
        } catch (DuplicateKeyException e) {
            throw new BizException("该邮箱已被使用");
        } catch (Exception e) {
            log.error("更新邮箱失败", e);
            throw new BizException("更新邮箱失败");
        }
    }

    /**
     * 更新用户头像
     * @param avatarUrl
     */
    @Override
    public void updateAvater(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            throw new BizException("头像URL不能为空");
        }
        
        try {
            Long userId = ThreadLocalUtil.getCurrentId();
            User user = new User();
            user.setAvatarUrl(avatarUrl);
            user.setId(userId);
            userMapper.update(user);
            log.info("用户头像更新成功: userId={}", userId);
        } catch (Exception e) {
            log.error("更新头像失败", e);
            throw new BizException("更新头像失败");
        }
    }

    /**
     * 查询用户角色
     * @param userId
     * @return
     */
    @Override
    public List<Role> findUserRolesById(Long userId) {
        return userMapper.getUserRolesById(userId);
    }

    /**
     * 通过角色查询权限
     * @param roles
     * @return
     */
    @Override
    public List<Permission> findUserPermissionsById(List<Role> roles) {
        return userMapper.findPermissionsByRoles(roles);
    }

    @Override
    public List<User> searchUsers(String keyword) {
        return userMapper.searchByUsername(keyword);
    }

    @Override
    public List<User> getUsersByRoleId(Integer roleId) {
        return userMapper.getUsersByRoleId(roleId);
    }
}
