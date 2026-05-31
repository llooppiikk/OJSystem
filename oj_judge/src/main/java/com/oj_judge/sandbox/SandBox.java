package com.oj_judge.sandbox;

import com.oj_judge.common.exception.*;
import com.oj_judge.dockerpool.CmdExecResult;
import com.oj_judge.dockerpool.CodeExecContainer;
import com.oj_judge.pojo.CodeRunResult;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public abstract class SandBox {

    protected CodeExecContainer container;

    public SandBox(CodeExecContainer codeExecContainer) {
        this.container = codeExecContainer;
    }

    /**
     * 构建编译命令
     * @return 编译命令数组
     */
    abstract String[] buildCompileCommand();
    /**
     * 构建运行命令
     * @return 运行命令数组
     */
    abstract String[] buildRunCommand();

    /**
     * 构建代码文件名
     * @return 代码文件名
     */
    abstract String buildCodeFileName();

    /**
     * 编译代码（如果是编译型语言）
     * @param container 当前容器对象
     */
    public void compile(CodeExecContainer container){
        String[] compileCommand = buildCompileCommand();
        CmdExecResult res = null;
        try {
            res = container.execCmd(compileCommand, 10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new SystemException("编译代码时被中断", e);
        }
        if (res.getExitCode() != 0) {
            throw new CompilationException("编译错误: " + res.getStderr());
        }
    }

    private String[] buildTimeCommand() {
        return new String[]{"time", "-f", "__TIME__:%U %S %E %M"};
    }

    /**
     * 执行代码
     * @param container 当前容器对象
     * @param stdin 标准输入流
     * @return 代码运行结果
     */
    public CodeRunResult execute(CodeExecContainer container, String stdin) {
        // 将输入写入临时文件
        String inputFilePath = container.getHostWorkingDir() + "/input.txt";
        File inputFile = new File(inputFilePath);
        try (FileWriter writer = new FileWriter(inputFile)) {
            writer.write(stdin != null ? stdin : "");
        } catch (IOException e) {
            throw new SystemException("保存输入文件失败", e);
        }
        
        // 使用 /bin/sh -c 和文件重定向来执行命令
        String runCmd = String.join(" ", buildRunCommand());
        String shellCmd = "time -f '__TIME__:%U %S %E %M' " + runCmd + " < /app/input.txt";
        String[] cmd = new String[]{"/bin/sh", "-c", shellCmd};
        
        CmdExecResult res = null;
        try {
            // 不再传递 stdin，改为通过文件重定向
            res = container.execCmd(cmd, 10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new SystemException("运行代码时出错", e);
        }

        if(res.isTimeout()) throw new TimeLimitExceededException();

        // 检查容器是否oom
        if (Boolean.TRUE.equals(container.inspectContainer().getState().getOOMKilled())) {
            throw new MemoryLimitExceededException();
        }
        // 检查是否运行出错 stderr返回值预期格式：__TIME__:用户态CPU时间 内核态CPU时间 总耗时:分钟:秒 最大内存(KB)
        if (res.getStderr().startsWith("__TIME__:")) {
            //按空格分割，去掉 "__TIME__:" 前缀
            String[] parts = res.getStderr().substring(9).trim().split("\\s+");
            // 将时间转换为毫秒 parts[2] 是总耗时（格式 M:SS.ms） 取冒号后的秒数部分 × 1000 转为毫秒
            long timeUsed = (long)(Double.parseDouble(parts[2].split(":")[1]) * 1000);
            //内存使用量 (KB)
            long memoryUsed = Long.parseLong(parts[3].trim());
            return new CodeRunResult(res.getStdout(), timeUsed, memoryUsed);
        }else{
            throw new RuntimeErrorException(res.getStderr().split("__TIME__:")[0].trim());
        }
    }


    /**
     * 保存代码到指定工作目录
     * @param code 代码内容
     */
    public void saveCode(String code) {
        File file = new File(container.getHostWorkingDir() + "/" + buildCodeFileName());
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(code);
        } catch (IOException e) {
            throw new SystemException("保存代码文件失败", e);
        }
    }
}
