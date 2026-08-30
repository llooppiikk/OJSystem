package com.oj_system.mapper;

import com.oj_system.pojo.entity.Permission;
import com.oj_system.pojo.entity.Role;
import com.oj_system.pojo.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
* @author 狗蛋儿
* @description 针对表【user(用户表)】的数据库操作Mapper
* @createDate 2026-03-05 14:17:26
* @Entity generator.domain.User
*/
@Mapper
public interface UserMapper{
    /**
     * 根据邮箱查询用户
     * @param email
     * @return
     */
    @Select("select * from user where email = #{email}")
    User findByEmail(String email);

    /**
     * 根据用户名查询用户
     * @param username
     * @return
     */
    @Select("select * from user where username = #{username}")
    User findByUsername(String username);

    /**
     * 根据手机号查询用户
     * @param phoneNumber
     * @return
     */
    @Select("select * from user where phone_number = #{phoneNumber}")
    User findByPhoneNumber(String phoneNumber);

    /**
     * 根据用户id查询用户
     * @param userId
     * @return
     */
    @Select("select * from user where id = #{userId}")
    User findById(Long userId);

    /**
     * 插入新用户
     * @param user
     */
    //将自增的主键id传回给参数user对象
    @Insert("insert into user(username, password, email, create_time, update_time) " +
            "values(#{username}, #{password}, #{email}, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    /**
     * 修改用户密码
     * @param id
     * @param password
     */
    @Update("update user set password = #{password}, update_time = now() where id = #{id}")
    void updatePsw(Long id, String password);

    /**
     * 根据用户id查询用户角色
     * @param userId
     * @return
     */
    @Select("select r.* from user_role ur left join role r on ur.role_id = r.id where ur.user_id = #{userId}")
    List<Role> getUserRolesById(Long userId);

    /**
     * 修改用户信息通用方法
     * @param user
     */
    void update(User user);

    List<Permission> findPermissionsByRoles(@Param("roles") List<Role> roles);

    @Select("select id, username, email from user where username like concat('%', #{keyword}, '%') limit 20")
    List<User> searchByUsername(String keyword);

    @Select("select u.id, u.username, u.email from user u inner join user_role ur on u.id = ur.user_id where ur.role_id = #{roleId}")
    List<User> getUsersByRoleId(Long roleId);

    @Insert("insert into user_role(user_id, role_id) values(#{userId}, #{roleId})")
    void addRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

}




