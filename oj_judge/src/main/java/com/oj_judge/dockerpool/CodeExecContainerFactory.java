package com.oj_judge.dockerpool;


import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;

import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author 狗蛋
 * @Param 代码执行容器工厂类
 * @date 2026/3/2
 * @description: CodeExecContainerFactory 类用于创建 CodeExecContainer 实例
 */
public class CodeExecContainerFactory implements DockerContainerFactory<CodeExecContainer> {

    private final DockerClient dockerClient;
    private final String hostWorkingDir;
    private final String containerWorkingDir;
    private final int memoryLimitMb;
    private final String imageName;

    public CodeExecContainerFactory(DockerClient dockerClient,
                                    String hostWorkingDir,
                                    String containerWorkingDir,
                                    int memoryLimitMb,
                                    String imageName) {
        this.dockerClient = dockerClient;
        this.hostWorkingDir = hostWorkingDir;
        this.containerWorkingDir = containerWorkingDir;
        this.memoryLimitMb = memoryLimitMb;
        this.imageName = imageName;
    }

    /**
     * 沙箱约束配置
     * @param hostWorkDir 工作目录
     * @return HostConfig 对象
     */
    private HostConfig buildHostConfig(String hostWorkDir) {
        Map<String, String> tmpFs = new HashMap<>();
        tmpFs.put("/tmp", "rw,noexec,nosuid,size=64m");

        return HostConfig.newHostConfig()
                // 挂载工作目录
                .withBinds(new Bind(hostWorkDir, new Volume(containerWorkingDir)))
                // 限制内存使用
                .withMemory(memoryLimitMb * 1024 * 1024L)
                // 限制 swap 使用
                .withMemorySwap(memoryLimitMb * 1024 * 1024L)
                // 限制 CPU 使用
                .withCpuPeriod(100000L)
                .withCpuQuota(100000L)
                // 限制进程数量
                .withPidsLimit(50L)
                // 禁用网络
                .withNetworkMode("none")
                // 文件系统只读
                .withReadonlyRootfs(true)
                // 临时文件系统，仅/tmp可写
                .withTmpFs(tmpFs);
    }

    // 创建一个 CodeExecContainer 实例
    public CodeExecContainer createDockerContainer(String containerName) {

        String hostWorkDir = Paths.get(this.hostWorkingDir).toAbsolutePath().toString();

        hostWorkDir = hostWorkDir + "/" + UUID.randomUUID().toString();

        CreateContainerResponse createRes = dockerClient.createContainerCmd(imageName)
                .withHostConfig(buildHostConfig(hostWorkDir))
                .withName(containerName)
                .withWorkingDir(containerWorkingDir)
                .exec();

        return new CodeExecContainer(
                dockerClient,
                createRes.getId(),
                containerName,
                hostWorkDir);
    }

    // 创建一个 CodeExecContainer 实例
    public CodeExecContainer createDockerContainer() {

        String hostWorkDir = Paths.get(this.hostWorkingDir).toAbsolutePath().toString();

        hostWorkDir = hostWorkDir + "/" + UUID.randomUUID();

        CreateContainerResponse createRes = dockerClient.createContainerCmd(imageName)
                .withHostConfig(buildHostConfig(hostWorkDir))
                .withWorkingDir(containerWorkingDir)
                .exec();

        return new CodeExecContainer(dockerClient, createRes.getId(), "", hostWorkDir);
    }

}
