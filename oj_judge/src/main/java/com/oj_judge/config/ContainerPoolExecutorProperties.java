package com.oj_judge.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 容器池执行器属性配置类
 */
@Component
@ConfigurationProperties(prefix = "z-judger.docker.pool")
@Data
public class ContainerPoolExecutorProperties {

    // 最大连接数
    private int maxPoolSize;
    // 保持连接时间
    private long keepStartTime;
    // 镜像名称
    private String imageName;
    // 容器工作目录
    private String containerWorkingDir;
    // 主机工作目录
    private String hostWorkingDir;
    // 内存限制
    private int memoryLimitMb;

}
