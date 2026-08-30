package com.oj_system.pojo.dto;

import jakarta.validation.constraints.Email;
import lombok.Builder;
import lombok.Data;

/**
 * @date 2026/1/11
 * @description: 发送邮箱验证码 DTO
 */
@Data
public class SendCodeDTO {
    @Email
    private String email;   //目标邮箱
    private String businessType;    //业务类型，如register、login、reset_password等
}
