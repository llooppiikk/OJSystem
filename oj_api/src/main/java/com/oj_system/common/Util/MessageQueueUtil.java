package com.oj_system.common.Util;

import com.oj_system.pojo.entity.JudgeTask;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

/**
 * 消息队列工具类:发送消息
 */
@Component
@RequiredArgsConstructor
public class MessageQueueUtil {

    private final RocketMQTemplate rocketMQTemplate;

    public void sendJudgeTask(JudgeTask judgeTask) {
        rocketMQTemplate.syncSend("judge_task_topic", judgeTask);
    }
}
