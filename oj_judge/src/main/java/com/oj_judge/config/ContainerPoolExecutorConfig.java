package com.oj_judge.config;

import com.github.dockerjava.api.DockerClient;
import com.oj_judge.dockerpool.CodeExecContainer;
import com.oj_judge.dockerpool.CodeExecContainerFactory;
import com.oj_judge.dockerpool.ContainerPoolExecutor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * 容器池执行器配置类
 */
@Configuration
@RequiredArgsConstructor
public class ContainerPoolExecutorConfig {

    private final ContainerPoolExecutorProperties prop;

    private final DockerClient dockerClient;

    @Bean
    public ContainerPoolExecutor<CodeExecContainer> containerPoolExecutor() {
        return new ContainerPoolExecutor<>(
                prop.getMaxPoolSize(),
                prop.getKeepStartTime(),
                TimeUnit.MINUTES,
                new CodeExecContainerFactory(
                        dockerClient,
                        prop.getHostWorkingDir(),
                        prop.getContainerWorkingDir(),
                        prop.getMemoryLimitMb(),
                        prop.getImageName()
                )
        );
    }
}
