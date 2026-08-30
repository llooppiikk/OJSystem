package com.oj_system.mapper;

import com.github.pagehelper.Page;
import com.oj_system.pojo.dto.ContestDTO;
import com.oj_system.pojo.entity.Contest;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj_system.pojo.enums.ContestStatus;
import com.oj_system.pojo.vo.ContestPageVO;
import com.oj_system.pojo.vo.ContestProblemVO;
import com.oj_system.pojo.vo.ContestRankingVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
* @author 狗蛋儿
* @description 针对表【contest(竞赛表)】的数据库操作Mapper
* @createDate 2026-03-05 14:17:26
* @Entity generator.domain.Contest
*/
@Mapper
public interface ContestMapper {

    /**
     * 添加比赛
     * @param contest 比赛信息
     */
    @Insert("insert into contest(title, description, start_time, end_time, duration, status, visible, type, password, create_user) " +
            "values(#{title}, #{description}, #{startTime}, #{endTime}, #{duration}, #{status}, #{visible}, #{type}, #{password}, #{createUser})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Contest contest);

    /**
     * 获取当前用户创建的比赛列表
     * @return 比赛列表
     */
    @Select("select * from contest where create_user = #{userId}")
    List<Contest> getContestList(Long userId);

    /**
     * 修改比赛
     * @param contest 比赛信息
     */
    void updateContest(Contest contest);

    /**
     * 删除比赛
     * @param id 比赛id
     */
    @Delete("delete from contest where id = #{id}")
    void deleteContest(Long id);

    /**
     * 获取比赛详细信息
     * @param id 比赛id
     * @return 比赛详细信息
     */
    @Select("select * from contest where id = #{id}")
    Contest getContestById(Long id);

    /**
     * 用SQL动态计算比赛状态（与列表查询一致，避免Java/MySQL时区差异）
     */
    @Select("SELECT CASE WHEN start_time > NOW() THEN 0 WHEN end_time < NOW() THEN 2 ELSE 1 END FROM contest WHERE id = #{id}")
    Integer getContestStatusById(Long id);

    /**
     * 获取所有比赛
     * @return
     */
    @Select("select * from contest")
    List<Contest> getAllContests();

    /**
     * 更新比赛状态
     * @param id 比赛id
     * @param status 比赛状态
     */
    @Update("update contest set status = #{status} where id = #{id}")
    void updateContestStatus(Long id, Integer status);

    /**
     * 报名比赛
     * @param contestId
     */
    @Insert("insert into contest_user(contest_id, user_id) values(#{contestId}, #{userId})")
    void registerContest(Long contestId, Long userId);

    /**
     * 获取报名人数
     * @param contestId 比赛id
     */
    @Select("select count(*) from contest_user where contest_id = #{contestId}")
    int getRegisterCount(Long contestId);

    /**
     * 添加题目到比赛
     * @param contestId 比赛id
     * @param pid 题目id
     * @param displayId 题目显示id
     */
    @Insert("insert into contest_problem(contest_id, pid, display_id) values(#{contestId}, #{pid}, #{displayId})")
    void addProblemToContest(Long contestId, Long pid, String displayId);

    /**
     * 获取比赛中的题目
     * @param contestId
     * @return
     */
    List<ContestProblemVO> getContestProblems(Long contestId);

    /**
     * 获取比赛中和未开始的比赛
     * @return
     */
    @Select("select * from contest where status = 0 or status = 1")
    List<Contest> getActiveOrUpcomingContests();

    /**
     * 获取公开比赛
     * @return
     */
    @Select("select * from contest where visible = 0")
    List<Contest> getPublicContests();

    /**
     * 分页查询比赛
     * @param keyword
     * @param status
     * @param type
     * @return
     */
    Page<ContestPageVO> page(String keyword, Integer status, Integer type);

    /**
     * 获取题目在比赛中的显示ID
     */
    @Select("SELECT display_id FROM contest_problem WHERE contest_id = #{contestId} AND pid = #{pid}")
    String getDisplayId(@Param("contestId") Long contestId, @Param("pid") Long pid);

    /**
     * 获取比赛排行榜数据
     */
    List<ContestRankingVO> getContestRankingData(Long contestId);

    /**
     * 从比赛中移除题目
     */
    @Delete("delete from contest_problem where contest_id = #{contestId} and pid = #{pid}")
    void removeProblemFromContest(@Param("contestId") Long contestId, @Param("pid") Integer pid);

    /**
     * 分页查询当前用户创建的比赛
     */
    Page<ContestPageVO> pageMyContests(@Param("userId") Long userId, @Param("keyword") String keyword);

    /**
     * 检查用户是否已报名
     */
    @Select("SELECT COUNT(*) > 0 FROM contest_user WHERE contest_id = #{contestId} AND user_id = #{userId}")
    boolean isUserRegistered(@Param("contestId") Long contestId, @Param("userId") Long userId);

    /**
     * 设置用户的比赛开始时间（仅首次）
     */
    @Update("UPDATE contest_user SET start_time = NOW() WHERE contest_id = #{contestId} AND user_id = #{userId} AND start_time IS NULL")
    int setUserStartTime(@Param("contestId") Long contestId, @Param("userId") Long userId);

    /**
     * 获取用户的比赛开始时间
     */
    @Select("SELECT start_time FROM contest_user WHERE contest_id = #{contestId} AND user_id = #{userId}")
    java.sql.Timestamp getUserStartTime(@Param("contestId") Long contestId, @Param("userId") Long userId);
}





