package com.oj_judge.service.impl;

import com.oj_judge.common.enums.LanguageType;
import com.oj_judge.common.exception.CompilationException;
import com.oj_judge.common.exception.MemoryLimitExceededException;
import com.oj_judge.common.exception.RuntimeErrorException;
import com.oj_judge.common.exception.SystemException;
import com.oj_judge.common.exception.TimeLimitExceededException;
import com.oj_judge.dockerpool.CodeExecContainer;
import com.oj_judge.dockerpool.ContainerPoolExecutor;
import com.oj_judge.enums.JudgeStatus;
import com.oj_judge.pojo.*;
import com.oj_judge.sandbox.SandBox;
import com.oj_judge.sandbox.SandBoxFactory;
import com.oj_judge.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
public class JudgeServiceImpl implements JudgeService {

    private final ContainerPoolExecutor<CodeExecContainer> pool;

    /**
     * 执行判题任务的方法
     * @param task
     * @return
     */
    @Override
    public JudgeResult judge(JudgeTask task) {

        JudgeResult result = new JudgeResult();
        result.setTaskId(task.getTaskId());
        result.setFullJudge(task.getFullJudge());

        CodeExecContainer container = null;
        try {
            container = pool.acquireContainer();
            // 按照不同的语言类型创建对应的沙箱实例
            SandBoxFactory sandBoxFactory = new SandBoxFactory(LanguageType.fromValue(task.getLanguage()));
            SandBox sandBox = sandBoxFactory.createSandBox(container);

            sandBox.saveCode(task.getCode());

            sandBox.compile(container);

            List<TestCase> testCases = task.getTestCases();
            long maxTimeUsed = 0L;
            long maxMemoryUsed = 0L;
            for(TestCase testCase : testCases) {
                TestCaseResult caseResult = new TestCaseResult();
                caseResult.setId(testCase.getId());


                CodeRunResult codeRunResult = new CodeRunResult();
                boolean hasError = false;
                try {
                    codeRunResult = sandBox.execute(container, testCase.getInput());
                } catch (TimeLimitExceededException e) {
                    caseResult.setStatus(JudgeStatus.TIME_LIMIT_EXCEEDED); // TLE
                    hasError = true;
                } catch (MemoryLimitExceededException e){
                    caseResult.setStatus(JudgeStatus.MEMORY_LIMIT_EXCEEDED); // MLE
                    hasError = true;
                } catch (RuntimeErrorException e){
                    caseResult.setStatus(JudgeStatus.RUNTIME_ERROR); // RE
                    caseResult.setErrorMessage(e.getMessage());
                    hasError = true;
                }

                // 如果发生错误，跳过后续检查
                if (!hasError) {
                    if(codeRunResult.getTimeUsed() > task.getTimeLimit()){
                        caseResult.setStatus(JudgeStatus.TIME_LIMIT_EXCEEDED);
                    }
                    // memoryUsed 单位是 KB，memoryLimit 单位是 MB，需要转换
                    if(codeRunResult.getMemoryUsed() > task.getMemoryLimit() * 1024L) {
                        caseResult.setStatus(JudgeStatus.MEMORY_LIMIT_EXCEEDED);
                    }

                    // 没有TLE也没有MLE，则比较输出。
                    if(caseResult.getStatus() == null){
                        String expectedOutput = testCase.getOutput();
                        String actualOutput = codeRunResult.getStdout();

                        // 去除首尾多余的空白字符
                        expectedOutput = expectedOutput.trim();
                        actualOutput = actualOutput.trim();

                        caseResult.setStatus(expectedOutput.equals(actualOutput) ?
                                JudgeStatus.ACCEPTED : JudgeStatus.WRONG_ANSWER);

                        maxTimeUsed = Math.max(maxTimeUsed, codeRunResult.getTimeUsed());
                        maxMemoryUsed = Math.max(maxMemoryUsed, codeRunResult.getMemoryUsed());

                        // 单个用例设置耗时和内存使用
                        caseResult.setTimeUsed(codeRunResult.getTimeUsed());
                        caseResult.setMemoryUsed(codeRunResult.getMemoryUsed());
                    }
                }

                //  若单个用例没有AC，则设置整个结果的状态
                if(!caseResult.getStatus().equals(JudgeStatus.ACCEPTED)) {
                    result.setStatus(caseResult.getStatus());
                }

                // 非全评测模式下，如果测试点不通过，则不需要继续执行后续测试点
                if(!task.getFullJudge() && !caseResult.getStatus().equals(JudgeStatus.ACCEPTED)){
                    return JudgeResult.builder()
                            .taskId(task.getTaskId())
                            .status(caseResult.getStatus())
                            .timeUsed(maxTimeUsed)
                            .memoryUsed(maxMemoryUsed)
                            .fullJudge(false)
                            .build();
                }
                result.getTestCaseResults().add(caseResult);
            }

            // 全部测试点测评完成
            if(result.getStatus() == null) {
                result.setStatus(JudgeStatus.ACCEPTED);
            }
            result.setTimeUsed(maxTimeUsed);
            result.setMemoryUsed(maxMemoryUsed);
        } catch (SystemException e) {
            result.setStatus(JudgeStatus.SYSTEM_ERROR);
            result.setErrorMessage(e.getMessage());
        } catch (CompilationException e){
            result.setStatus(JudgeStatus.COMPILE_ERROR);
            result.setErrorMessage(e.getMessage());
        } catch (Exception e){
            result.setStatus(JudgeStatus.SYSTEM_ERROR);
            result.setErrorMessage("unknown error: " + e.getMessage());
        }finally {
            pool.releaseContainer(container);
        }
        return result;
    }
}

