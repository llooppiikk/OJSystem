package com.oj_system.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 测试示例用例请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSampleDTO implements Serializable {
    @NotNull(message = "题目ID不能为空")
    private Integer pid;  // 题目主键ID
    
    @NotBlank(message = "代码不能为空")
    private String code;
    
    @NotBlank(message = "编程语言不能为空")
    private String language;
}
