package com.oj_judge.sandbox;

import com.oj_judge.dockerpool.CodeExecContainer;

public class CppSandBox extends SandBox {

    public CppSandBox(CodeExecContainer codeExecContainer) {
        super(codeExecContainer);
    }

    @Override
    String[] buildCompileCommand() {
        return new String[]{"g++", "Main.cpp", "-o", "Main", "-O2", "-std=c++17"};
    }

    @Override
    String[] buildRunCommand() {
        return new String[]{"./Main"};
    }

    @Override
    String buildCodeFileName() {
        return "Main.cpp";
    }
}
