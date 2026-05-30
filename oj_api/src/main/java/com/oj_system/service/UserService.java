package com.oj_system.service;

import com.oj_system.pojo.dto.UpdateEmailDTO;
import com.oj_system.pojo.dto.UserInfoDTO;
import com.oj_system.pojo.entity.Permission;
import com.oj_system.pojo.entity.Role;
import com.oj_system.pojo.entity.User;

import java.util.List;

public interface UserService {
    /**
     * 根据用户id查询用户
     * @param userId
     * @return
     */
    User findUserById(Long userId);

    /**
     * 根据用户名查询用户
     * @param username
     * @return
     */
    User findUserByName(String username);

    /**
     * 获取用户信息
     * @return
     */
    UserInfoDTO findUserInfo();

    /**
     * 更新用户邮箱
     * @param updateEmailDTO
     */
    void updateEmail(UpdateEmailDTO updateEmailDTO);

    /**
     * 更新用户头像
     * @param avatarUrl
     */
    void updateAvater(String avatarUrl);

    /**
     * 根据用户角色
     * @param userId
     * @return
     */
    List<Role> findUserRolesById(Long userId);

    /**
     * 查询用户权限
     * @param roles
     * @return
     */
    List<Permission> findUserPermissionsById(List<Role> roles);

    /**
     * 根据用户名搜索用户
     */
    List<User> searchUsers(String keyword);

    /**
     * 获取拥有指定角色的用户列表
     */
    List<User> getUsersByRoleId(Integer roleId);

}
