package com.oj_system.security;

import com.oj_system.exception.model.BizException;
import com.oj_system.pojo.entity.Permission;
import com.oj_system.pojo.entity.Role;
import com.oj_system.pojo.entity.User;
import com.oj_system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户详情服务实现
 * 负责加载用户信息和权限
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl {

    private final UserService userService;

    /**
     * 根据用户 ID 加载用户详情
     */
    public CustomUserDetails loadUserById(Long userId) {
        // 查询用户
        User user = userService.findUserById(userId);
        if (user == null) {
            log.error("用户不存在: userId={}", userId);
            throw new BizException("用户不存在");
        }

        // 查询用户角色
        List<Role> roles = userService.findUserRolesById(userId);
        
        // 查询用户权限
        List<Permission> permissions = userService.findUserPermissionsById(roles);
        
        // 提取权限名称
        List<String> permissionNames = permissions.stream()
                .map(Permission::getName)
                .collect(Collectors.toList());

        log.debug("加载用户 {} 的权限: {}", userId, permissionNames);

        return new CustomUserDetails(userId, user.getUsername(), permissionNames);
    }
}
