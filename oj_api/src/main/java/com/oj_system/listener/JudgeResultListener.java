package com.oj_system.listener;

import com.oj_system.pojo.entity.JudgeResult;
import com.oj_system.service.JudgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RocketMQMessageListener(topic = "judge_result_topic",consumerGroup = "oj-consumer-group-result")
@RequiredArgsConstructor
public class JudgeResultListener implements RocketMQListener<JudgeResult> {

    private final JudgeService judgeService;

    @Override
    public void onMessage(JudgeResult judgeResult) {
        log.info("JUDGE RESULT: {}", judgeResult);
        
        // 更新提交记录（含比赛提交的额外处理）
        judgeService.updateContestSubmission(judgeResult);
    }
}
