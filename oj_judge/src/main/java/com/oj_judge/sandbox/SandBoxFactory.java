package com.oj_judge.sandbox;


import com.oj_judge.common.enums.LanguageType;
import com.oj_judge.dockerpool.CodeExecContainer;

/**
 * @author lixh
 * @since 2026/3/18 23:18
 */
public class SandBoxFactory {

    private final LanguageType language;

    public SandBoxFactory(LanguageType language) {
        this.language = language;
    }

    public SandBox createSandBox(CodeExecContainer container) {
        switch (language) {
            case JAVA:
                return new JavaSandBox(container);
            case C:
                return new CSandBox(container);
            case CPP:
                return new CppSandBox(container);
            case PYTHON:
                return new PythonSandBox(container);
            default:
                throw new IllegalArgumentException("不支持的语言类型: " + language);
        }
    }
}
