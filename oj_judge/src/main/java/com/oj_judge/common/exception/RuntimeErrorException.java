package com.oj_judge.common.exception;

public class RuntimeErrorException extends JudgeException {
    public RuntimeErrorException(String details) {
        super("Runtime error", 1003, details);
    }
}
