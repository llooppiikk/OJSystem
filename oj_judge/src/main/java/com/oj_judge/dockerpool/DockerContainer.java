package com.oj_judge.dockerpool;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.StreamType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Getter
@AllArgsConstructor
public abstract class DockerContainer {

    protected DockerClient dockerClient;

    protected String containerId; // 容器ID

    protected String containerName; // 容器名称

    @Setter
    protected long lastUsedTime; // 最后使用时间

    // 启动容器
    public void start() {
        dockerClient.startContainerCmd(containerId).exec();
    }

    // 停止容器
    public void stop() {
        dockerClient.stopContainerCmd(containerId).exec();
    }

    /**
     * 创建执行命令
     * 可以传入标准输入、标准输出和错误输出的流
     * @param cmd 命令
     * @return 执行命令的ID
     */
    public ExecCreateCmdResponse createCmd(String... cmd) {
        return dockerClient.execCreateCmd(containerId)
                // 输入、输出和错误输出都使用标准输入输出
                .withAttachStdout(true)//标准输出流
                .withAttachStderr(true)//错误输出流
                .withAttachStdin(true)//标准输入流
                .withCmd(cmd)//命令
                .exec();
    }

    /**
     * 执行命令(无输入)
     * @param cmd
     * @param timeout
     * @param unit
     * @return
     * @throws InterruptedException
     */
    public CmdExecResult execCmd(String[] cmd, int timeout, TimeUnit unit) throws InterruptedException {

        // 创建执行命令
        String execID = this.createCmd(cmd).getId();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        // 执行命令
        boolean awaited = dockerClient.execStartCmd(execID)
                //使用 ResultCallback.Adapter 异步接收命令输出的每一帧数据
                .exec(new ResultCallback.Adapter<Frame>() {
                    @Override
                    public void onNext(Frame frame) { //每帧数据到达时调用
                        try {
                            if (frame.getStreamType() == StreamType.STDOUT) {
                                out.write(frame.getPayload());
                            } else if (frame.getStreamType() == StreamType.STDERR) {
                                err.write(frame.getPayload());
                            }
                        } catch (IOException e) {
                            throw new RuntimeException("Error writing to output streams", e);
                        }
                    }
                }).awaitCompletion(timeout, unit);//阻塞等待完成或超时
        //查询命令退出码（0=正常，非0=错误）
        long exitCode = dockerClient.inspectExecCmd(execID).exec().getExitCode();

        return CmdExecResult.builder()
                .stdout(out.toString(StandardCharsets.UTF_8))
                .stderr(err.toString(StandardCharsets.UTF_8))
                .isTimeout(!awaited)//超时标记
                .exitCode((int) exitCode) //退出码
                .build();
    }

    /**
     * 执行命令（有输入）
     * @param cmd
     * @param stdin
     * @param timeout
     * @param unit
     * @return
     * @throws InterruptedException
     */
    public CmdExecResult execCmd(String[] cmd, String stdin, int timeout, TimeUnit unit) throws InterruptedException {

        String execID = this.createCmd(cmd).getId();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        InputStream in = new ByteArrayInputStream(stdin.getBytes());

        boolean awaited = dockerClient.execStartCmd(execID)
                .withStdIn(in)
                .exec(new ResultCallback.Adapter<Frame>() {
                    @Override
                    public void onNext(Frame frame) {
                        try {
                            if (frame.getStreamType() == StreamType.STDOUT) {
                                out.write(frame.getPayload());
                            } else if (frame.getStreamType() == StreamType.STDERR) {
                                err.write(frame.getPayload());
                            }
                        } catch (IOException e) {
                            throw new RuntimeException("Error writing to output streams", e);
                        }
                    }
                }).awaitCompletion(timeout, unit);

        long exitCode = dockerClient.inspectExecCmd(execID).exec().getExitCode();

        return CmdExecResult.builder()
                .stdout(out.toString(StandardCharsets.UTF_8))
                .stderr(err.toString(StandardCharsets.UTF_8))
                .isTimeout(!awaited)
                .exitCode((int) exitCode)
                .build();
    }

    /**
     * 查看容器信息
     *
     * @return 容器信息
     */
    public InspectContainerResponse inspectContainer() {
        return dockerClient.inspectContainerCmd(containerId).exec();
    }

    /**
     * 判断容器是否在运行
     *
     * @return 是否在运行
     */
    public boolean isRunning() {
        return Boolean.TRUE.equals(inspectContainer().getState().getRunning());
    }

    /**
     * 判断容器是否被OOM杀死
     * @return 是否OOMKilled
     */
    public boolean isOOMKilled() {
        return Boolean.TRUE.equals(inspectContainer().getState().getOOMKilled());
    }
}
