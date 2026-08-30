package com.oj_system.controller.oj;

import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.result.Result;
import com.oj_system.pojo.vo.ContestPageVO;
import com.oj_system.pojo.vo.ContestProblemVO;
import com.oj_system.pojo.vo.ContestRankingVO;
import com.oj_system.pojo.vo.ContestVO;
import com.oj_system.service.ContestService;
import com.oj_system.service.JudgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.oj_system.common.constant.PermissionConstants.CONTEST_JOIN;
import static com.oj_system.common.constant.PermissionConstants.CONTEST_SUBMIT;

/**
 * @author zazhi
 * @date 2025/2/11
 * @description:
 */
@RestController
@RequestMapping("/api/contest")
@Slf4j
@Tag(name = "比赛模块")
public class ContestController {

    @Autowired
    ContestService contestService;

    @Autowired
    JudgeService judgeService;

    @GetMapping("/list")
    @Operation(summary = "获取比赛列表")
    public Result<PageResult<ContestPageVO>> getContest(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "contestStatus", required = false) Integer contestStatus,
            @RequestParam(value = "type", required = false) Integer type
    ) {
        log.info("获取比赛列表");

        return Result.success(contestService.page(pageNum, pageSize, keyword, contestStatus, type));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取比赛详细信息")
    public Result<ContestVO> getContestDetail(@PathVariable Long id) {
        log.info("获取比赛详细信息");

        return Result.success(contestService.getContestDetail(id));
    }

    @PostMapping("/register")
    @Operation(summary = "报名比赛")
    @PreAuthorize("hasAuthority('" + CONTEST_JOIN + "')")
    public Result registerContest(@RequestParam Long contestId) {
        log.info("报名比赛");

        contestService.registerContest(contestId);
        return Result.success();
    }

    // 查询比赛中的题目
    @GetMapping("/problem")
    @Operation(summary = "获取比赛题目")
    public Result<List<ContestProblemVO>> getContestProblems(@RequestParam Long contestId) {
        log.info("获取比赛题目");

        return Result.success(contestService.getContestProblems(contestId));
    }

    // 比赛中提交代码
    @PreAuthorize("hasAuthority('" + CONTEST_SUBMIT + "')")
    @PostMapping("/{contestId}/submit")
    @Operation(summary = "比赛中提交代码")
    public Result<Long> submitInContest(@PathVariable Long contestId, @RequestBody JudgeDTO dto) {
        log.info("比赛中提交代码: contestId={}", contestId);
        dto.setContestId(contestId);
        Long submissionId = judgeService.submitCode(dto);
        return Result.success(submissionId);
    }

    // 获取比赛排行榜
    @GetMapping("/{contestId}/ranking")
    @Operation(summary = "获取比赛排行榜")
    public Result<List<ContestRankingVO>> getRanking(@PathVariable Long contestId) {
        log.info("获取比赛排行榜: contestId={}", contestId);
        return Result.success(contestService.getRanking(contestId));
    }

    // 获取当前用户在比赛中的剩余时间（秒）
    @GetMapping("/{contestId}/my-time")
    @Operation(summary = "获取当前用户在比赛中的剩余时间（秒）")
    public Result<Long> getMyRemainingTime(@PathVariable Long contestId) {
        Long userId = ThreadLocalUtil.getCurrentId();
        long remaining = contestService.getUserRemainingSeconds(contestId, userId);
        return Result.success(remaining);
    }

}
