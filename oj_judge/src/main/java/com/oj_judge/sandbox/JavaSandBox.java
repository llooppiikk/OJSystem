package com.oj_judge.sandbox;

import com.oj_judge.dockerpool.CodeExecContainer;

/**
 * @author lixinhuan
 * @date 2026/3/14
 * @description: JavaSandBox 类实现了 SandBox 接口，用于处理 Java 代码的判题任务
 */
public class JavaSandBox extends SandBox{

    public JavaSandBox(CodeExecContainer codeExecContainer) {
        super(codeExecContainer);
    }
    @Override
    // 构建 Java 编译命令
    String[] buildCompileCommand() {
        return new String[]{"javac", "Main.java"};
    }

    @Override
    // 构建 Java 运行命令
    String[] buildRunCommand() {
        return new String[]{"java", "Main"};
    }
    @Override
    // 构建 Java 代码的文件名
    String buildCodeFileName() {
        return "Main.java";
    }

}
