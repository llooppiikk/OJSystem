package com.oj_system.controller.admin;

import com.oj_system.pojo.entity.Permission;
import com.oj_system.pojo.entity.Role;
import com.oj_system.pojo.entity.User;
import com.oj_system.pojo.result.Result;
import com.oj_system.service.AuthService;
import com.oj_system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.oj_system.common.constant.PermissionConstants.*;


/**
 * @author zazhi
 * @date 2024/11/9
 * @description: 管理员权限管理相关接口
 */
@RestController
@RequestMapping("/api/admin/auth")
// @Validated
// fix: @Validated「加在类上」会导致带有加了shiro鉴权认证注解的接口所在的类无法被knife4j扫描到。加在方法上不会有这个问题。
@Slf4j
@Tag(name = "权限管理")
public class AdminAuthController {

    @Autowired
    AuthService authService;

    @Autowired
    UserService userService;

    @PostMapping("/role")
    @Operation(summary = "添加角色")
    @PreAuthorize("hasAuthority('" + ROLE_ADD + "')")
    public Result addRole(@RequestParam String roleName, @RequestParam String description) {
        log.info("添加角色：{}, {}", roleName, description);
        authService.addRole(roleName, description);
        return Result.success();
    }

    @PutMapping("/role")
    @Operation(summary = "修改角色")
    @PreAuthorize("hasAuthority('" + ROLE_UPDATE + "')")
    public Result updateRole(@RequestBody Role role) {
        log.info("修改角色：{}", role);
        authService.updateRole(role);
        return Result.success();
    }

    @DeleteMapping("/role")
    @Operation(summary = "删除角色")
    @PreAuthorize("hasAuthority('" + ROLE_DELETE + "')")
    public Result deleteRole(@RequestParam Integer id) {
        log.info("删除角色：{}", id);
        authService.deleteRole(id);
        return Result.success();
    }

    @GetMapping("/role")
    @Operation(summary = "获取所有角色")
    @PreAuthorize("hasAuthority('" + ROLE_LIST + "')")
    public Result<List<Role>> getRoles() {
        log.info("获取所有角色");
        return Result.success(authService.getRoles());
    }

    //获取所有权限
    @GetMapping("/permission")
    @Operation(summary = "获取所有权限")
    @PreAuthorize("hasAuthority('" + PERMISSION_LIST + "')")
    public Result<List<Permission>> getPermissions() {
        log.info("获取所有权限");
        return Result.success(authService.getPermissions());
    }

    @PostMapping("/add-permission-to-role")
    @Operation(summary = "添加权限到角色")
    @PreAuthorize("hasAuthority('" + ROLE_ADD_PERMISSION + "')")
    public Result addPermissionToRole(@RequestParam Integer roleId, @RequestParam Integer permissionId) {
        log.info("添加权限到角色：{}, {}", roleId, permissionId);
        authService.addPermissionToRole(roleId, permissionId);
        return Result.success();
    }

    @PostMapping("/add-role-to-user")
    @Operation(summary = "添加角色到用户")
    @PreAuthorize("hasAuthority('" + USER_ADD_ROLE + "')")
    public Result addRoleToUser(@RequestParam Integer roleId, @RequestParam Long userId) {
        log.info("添加角色到用户：{}, {}", roleId, userId);
        authService.addRoleToUser(roleId, userId);
        return Result.success();
    }

    @GetMapping("/user/search")
    @Operation(summary = "搜索用户")
    @PreAuthorize("hasAuthority('" + ROLE_LIST + "')")
    public Result<List<User>> searchUsers(@RequestParam String keyword) {
        return Result.success(userService.searchUsers(keyword));
    }

    @DeleteMapping("/remove-role-from-user")
    @Operation(summary = "从用户移除角色")
    @PreAuthorize("hasAuthority('" + USER_ADD_ROLE + "')")
    public Result removeRoleFromUser(@RequestParam Integer roleId, @RequestParam Long userId) {
        log.info("从用户移除角色: roleId={}, userId={}", roleId, userId);
        authService.removeRoleFromUser(roleId, userId);
        return Result.success();
    }

    @GetMapping("/role/{roleId}/permissions")
    @Operation(summary = "获取角色的已有权限")
    @PreAuthorize("hasAuthority('" + ROLE_LIST + "')")
    public Result<List<Permission>> getRolePermissions(@PathVariable Integer roleId) {
        log.info("获取角色权限: roleId={}", roleId);
        return Result.success(authService.getPermissionsByRoleId(roleId));
    }

    @GetMapping("/role/{roleId}/users")
    @Operation(summary = "获取拥有指定角色的用户列表")
    @PreAuthorize("hasAuthority('" + ROLE_LIST + "')")
    public Result<List<User>> getRoleUsers(@PathVariable Integer roleId) {
        log.info("获取角色用户: roleId={}", roleId);
        return Result.success(userService.getUsersByRoleId(roleId));
    }

}
