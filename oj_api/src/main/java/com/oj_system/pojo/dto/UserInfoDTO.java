package com.oj_system.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author 狗蛋
 * @date 2025/12/31
 * @description: 用户基本信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO {

    private Long id;

    private String username;

    private String email;

    private String avatarUrl;

    private String cfUsername;

    private List<String> roles;

    private List<String> permissions;
}
