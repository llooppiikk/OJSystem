package com.oj_judge.dockerpool;

import com.github.dockerjava.api.DockerClient;
import lombok.Getter;

@Getter
public class CodeExecContainer extends DockerContainer{

    // 容器工作目录
    private final String hostWorkingDir;

    public CodeExecContainer(DockerClient dockerClient, String containerId, String containerName, String hostWorkingDir) {
        super(dockerClient, containerId, containerName, System.currentTimeMillis());
        this.hostWorkingDir = hostWorkingDir;
    }
}
