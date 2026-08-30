package com.oj_system.scheduler;

import com.oj_system.mapper.JudgeMapper;
import com.oj_system.pojo.entity.Submission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class SubmissionTimeoutChecker {

    private final JudgeMapper judgeMapper;

    @Value("${judge.submission.timeout-minutes:30}")
    private int timeoutMinutes;

    /**
     * 每分钟检查一次
     */
    @Scheduled(fixedRate = 60000)
    public void cleanStuckSubmissions() {
        List<Long> stuckIds = judgeMapper.findStuckPendingSubmissions(timeoutMinutes);
        if (stuckIds.isEmpty()) {
            return;
        }
        for (Long id : stuckIds) {
            Submission s = new Submission();
            s.setId(id);
            s.setStatus("SYSTEM_ERROR");
            s.setErrorMessage("判题超时，系统自动终止");
            judgeMapper.updateSubmission(s);
        }
        log.warn("清理了 {} 个卡住的提交", stuckIds.size());
    }
}
