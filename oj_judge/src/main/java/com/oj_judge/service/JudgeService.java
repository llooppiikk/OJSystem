package com.oj_judge.service;

import com.oj_judge.pojo.JudgeResult;
import com.oj_judge.pojo.JudgeTask;

public interface JudgeService {
    JudgeResult judge(JudgeTask judgeTask);
}
