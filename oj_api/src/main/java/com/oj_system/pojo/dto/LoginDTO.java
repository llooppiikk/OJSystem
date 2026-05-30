package com.oj_system.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {
    /**
     * 用户名或手机号或邮箱
     */
    @NotBlank(message = "用户名或手机号或邮箱不能为空")
    private String identification;
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;

}
