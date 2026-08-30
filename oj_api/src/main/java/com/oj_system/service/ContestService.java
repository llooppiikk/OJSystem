package com.oj_system.service;

import com.oj_system.pojo.dto.ContestDTO;
import com.oj_system.pojo.entity.Contest;
import com.oj_system.pojo.enums.ContestStatus;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.vo.ContestPageVO;
import com.oj_system.pojo.vo.ContestProblemVO;
import com.oj_system.pojo.vo.ContestRankingVO;
import com.oj_system.pojo.vo.ContestVO;

import java.util.List;

public interface ContestService {

    /**
     * 添加比赛
     * @param contestDTO 比赛信息
     */
    Contest createContest(ContestDTO contestDTO);


    /**
     * 获取当前用户创建的比赛列表
     * @return 比赛列表
     */
    List<Contest> getContestList();

    /**
     * 修改比赛
     * @param contestDTO 比赛信息
     */
    void updateContest(ContestDTO contestDTO);

    /**
     * 删除比赛
     * @param id 比赛id
     */
    void deleteContest(Long id);

    /**
     * 获取比赛详细信息
     * @param id 比赛id
     * @return 比赛详细信息
     */
    ContestVO getContestDetail(Long id);

    /**
     * 获取所有比赛
     * @return
     */
    List<Contest> getAllContests();

    /**
     * 更新比赛状态
     * @param id 比赛id
     * @param status 比赛状态
     */
    void updateContestStatus(Long id, Integer status);


    /**
     * 报名比赛
     * @param contestId
     */
    void registerContest(Long contestId);

    /**
     * 添加题目到比赛
     * @param contestId 比赛id
     * @param pid 题目id
     */
    void addProblemToContest(Long contestId, Long pid, String displayId);

    /**
     * 获取比赛题目
     * @param contestId 比赛id
     * @return 比赛题目
     */
    List<ContestProblemVO> getContestProblems(Long contestId);

    /**
     * 获取比赛中和未开始的比赛
     * @return
     */
    List<Contest> getActiveOrUpcomingContests();

    /**
     * 分页查询公开比赛
     * @param pageNum
     * @param pageSize
     * @param keyword
     * @param contestStatus
     * @param type
     * @return
     */
    PageResult<ContestPageVO> page(Integer pageNum, Integer pageSize, String keyword, Integer contestStatus, Integer type);

    /**
     * 获取比赛排行榜
     * @param contestId 比赛ID
     * @return 排行榜列表
     */
    List<ContestRankingVO> getRanking(Long contestId);

    /**
     * 从比赛中移除题目
     */
    void removeProblemFromContest(Long contestId, Integer pid);

    /**
     * 分页查询当前用户创建的比赛
     */
    PageResult<ContestPageVO> pageMyContests(Integer pageNum, Integer pageSize, Long userId, String keyword);

    /**
     * 获取用户在比赛中的剩余时间（秒），-1表示未参赛，-2表示比赛已结束
     */
    long getUserRemainingSeconds(Long contestId, Long userId);

    /**
     * 记录用户比赛开始时间（首次访问时）
     */
    void ensureUserStartTime(Long contestId, Long userId);

    /**
     * 检查用户比赛时间是否已耗尽（含30秒容错窗口）
     */
    boolean isUserTimeExpired(Long contestId, Long userId);
}
