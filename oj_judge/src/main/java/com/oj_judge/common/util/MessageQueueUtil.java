package com.oj_judge.common.util;

import com.oj_judge.pojo.JudgeResult;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageQueueUtil {

    private final RocketMQTemplate rocketMQTemplate;

    public void sendJudgeResult(JudgeResult judgeResult) {
        rocketMQTemplate.syncSend("judge_result_topic", judgeResult);
    }
}
