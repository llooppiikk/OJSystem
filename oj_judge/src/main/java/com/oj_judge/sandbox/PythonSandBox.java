package com.oj_judge.sandbox;

import com.oj_judge.dockerpool.CodeExecContainer;

public class PythonSandBox extends SandBox {

    public PythonSandBox(CodeExecContainer codeExecContainer) {
        super(codeExecContainer);
    }

    @Override
    public void compile(CodeExecContainer container) {
        // Python 是解释型语言，无需编译
    }

    @Override
    String[] buildCompileCommand() {
        return new String[0];
    }

    @Override
    String[] buildRunCommand() {
        return new String[]{"python3", "Main.py"};
    }

    @Override
    String buildCodeFileName() {
        return "Main.py";
    }
}
