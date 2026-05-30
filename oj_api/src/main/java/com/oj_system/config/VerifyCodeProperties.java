package com.oj_system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ojonline.verify.code")
@Data
public class VerifyCodeProperties {
    private long expire;//过期时间
    private int length;//长度
    private long interval;//间隔
}
