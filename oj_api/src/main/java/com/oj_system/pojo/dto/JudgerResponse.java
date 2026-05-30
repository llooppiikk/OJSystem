package com.oj_system.pojo.dto;

import lombok.Data;

/**
 * 接收Judger服务的响应包装类
 */
@Data
public class JudgerResponse {
    private Integer code;
    private String msg;
    private JudgerResultData data;
}
