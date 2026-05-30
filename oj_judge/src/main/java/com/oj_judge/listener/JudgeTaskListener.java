package com.oj_judge.listener;

import com.oj_judge.common.util.MessageQueueUtil;
import com.oj_judge.pojo.JudgeResult;
import com.oj_judge.pojo.JudgeTask;
import com.oj_judge.service.JudgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RocketMQMessageListener(
        topic = "judge_task_topic",      // 与生产者一致
        consumerGroup = "oj-consumer-group-task"  // 从配置文件读取
)
@RequiredArgsConstructor
public class JudgeTaskListener implements RocketMQListener<JudgeTask> {

    private final JudgeService judgeService;

    private final MessageQueueUtil messageQueueUtil;

    @Override
    public void onMessage(JudgeTask task) {
        log.info("收到判题任务：{}", task.getTaskId());

        // 执行判题
        JudgeResult result = judgeService.judge(task);

        // 发送判题结果
        messageQueueUtil.sendJudgeResult(result);
    }
}
