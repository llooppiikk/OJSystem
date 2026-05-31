package com.oj_judge.config;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * @author 狗蛋
 * @date 2025/12/16
 * @description: docker 配置类
 */

@Configuration
@Slf4j
public class DockerConfig {

    /**
     * 配置 Docker 客户端
     * @return DockerClient
     */
    @Bean
    public DockerClient dockerClient() {
        log.info("生成 Docker 客户端");
        // 创建默认配置，自动检测DOCKER_HOST环境变量或系统默认路径
        DockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder().build();

        // 创建 HTTP 客户端
        DockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                // 设置 Docker 主机
                .dockerHost(config.getDockerHost())
                // 设置 SSL 配置
                .sslConfig(config.getSSLConfig())
                // 设置最大连接数
                .maxConnections(100)
                // 设置连接超时时间
                .connectionTimeout(Duration.ofSeconds(30))
                // 读取超时
                .responseTimeout(Duration.ofSeconds(45))
                .build();
        // 组合配置和HTTP客户端，创建最终的DockerClient实例
        return DockerClientImpl.getInstance(config, httpClient);
    }
}
