package com.oj_judge.sandbox;

import com.oj_judge.dockerpool.CodeExecContainer;

public class CSandBox extends SandBox {

    public CSandBox(CodeExecContainer codeExecContainer) {
        super(codeExecContainer);
    }

    @Override
    String[] buildCompileCommand() {
        return new String[]{"gcc", "Main.c", "-o", "Main", "-O2", "-std=c11"};
    }

    @Override
    String[] buildRunCommand() {
        return new String[]{"./Main"};
    }

    @Override
    String buildCodeFileName() {
        return "Main.c";
    }
}
