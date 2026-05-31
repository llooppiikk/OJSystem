package com.oj_judge.service.impl;

import com.github.dockerjava.api.command.InspectContainerResponse;
import com.oj_judge.dockerpool.CodeExecContainer;
import com.oj_judge.dockerpool.ContainerPoolExecutor;
import com.oj_judge.pojo.ContainerInfo;
import com.oj_judge.service.DockerPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author 狗蛋
 * @date 2026/3/2
 * @description: DockerPoolServiceImpl 类实现了 DockerPoolService 接口，用于管理 Docker 容器池
 */
@Service
@RequiredArgsConstructor
public class DockerPoolServiceImpl implements DockerPoolService {

    private final ContainerPoolExecutor<CodeExecContainer> containerPoolExecutor;

    @Override
    public List<ContainerInfo> listAllContainers() {

        Set<CodeExecContainer> containers = containerPoolExecutor.getAllContainers();

        List<ContainerInfo> containerInfoList = new ArrayList<>();

        for(CodeExecContainer container : containers){
            //调 Docker API inspect 获取容器完整信息
            InspectContainerResponse inspectContainerResponse = container.inspectContainer();

            // 从 Docker 容器响应中提取信息
            ContainerInfo containerInfo = new ContainerInfo();
            containerInfo.setId(inspectContainerResponse.getId());
            containerInfo.setName(inspectContainerResponse.getName());
            containerInfo.setImage(inspectContainerResponse.getConfig().getImage());

            // 容器状态
            String dockerState = inspectContainerResponse.getState().getStatus();
            containerInfo.setState(dockerState);

            // 根据 Docker 状态设置我们的业务状态
            if ("running".equals(dockerState)) {
                containerInfo.setStatus("running");// 运行中
            } else if ("exited".equals(dockerState)) {
                containerInfo.setStatus("idle");// 空闲
            } else {
                containerInfo.setStatus("error");// 错误
            }

            // 设置创建时间
            containerInfo.setCreatedTime(inspectContainerResponse.getCreated());

            // 设置内存限制和使用情况（如果有的话）
            if (inspectContainerResponse.getHostConfig() != null &&
                inspectContainerResponse.getHostConfig().getMemory() != null) {
                containerInfo.setMemoryLimit(inspectContainerResponse.getHostConfig().getMemory());
            }

            // 设置端口映射信息
            if (inspectContainerResponse.getNetworkSettings() != null &&
                inspectContainerResponse.getNetworkSettings().getPorts() != null) {
                containerInfo.setPorts(inspectContainerResponse.getNetworkSettings().getPorts().toString());
            }

            // 可以从容器对象中获取使用者信息（如果 CodeExecContainer 有这个信息的话）
            // containerInfo.setUsedBy(container.getUsedBy()); // 需要根据实际的 CodeExecContainer 实现

            containerInfoList.add(containerInfo);
        }

        return containerInfoList;
    }
}
