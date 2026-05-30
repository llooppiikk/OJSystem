package com.oj_judge.dockerpool;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CmdExecResult {
    private String stdout;
    private String stderr;
    private boolean isTimeout;
    private int exitCode;
}
