package com.oj_system.controller.admin;

import com.oj_system.common.Util.ThreadLocalUtil;
import com.oj_system.pojo.dto.ContestDTO;
import com.oj_system.pojo.entity.Contest;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.result.Result;
import com.oj_system.pojo.vo.ContestPageVO;
import com.oj_system.service.ContestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static com.oj_system.common.constant.PermissionConstants.*;

/**
 * @author zazhi
 * @date 2025/2/10
 * @description: 管理员比赛相关接口
 */
@RestController
@RequestMapping("/api/admin/contest")
@Slf4j
@Tag(name = "比赛管理")
public class AdminContestController {

    @Autowired
    ContestService contestService;

    @PostMapping()
    @Operation(summary = "添加比赛")
    @PreAuthorize("hasAuthority('" + CONTEST_CREATE + "')")
    public Result<Contest> createContest(@RequestBody ContestDTO contestDTO) {
        log.info("添加比赛：{}", contestDTO);
        return Result.success(contestService.createContest(contestDTO));
    }

    @GetMapping("/list")
    @Operation(summary = "获取我创建的比赛列表（分页）")
    @PreAuthorize("hasAuthority('" + CONTEST_LIST + "')")
    public Result<PageResult<ContestPageVO>> getContest(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "keyword", required = false) String keyword) {
        log.info("获取我创建的比赛列表");
        Long userId = ThreadLocalUtil.getCurrentId();
        return Result.success(contestService.pageMyContests(pageNum, pageSize, userId, keyword));
    }

    @PutMapping()
    @Operation(summary = "修改比赛")
    @PreAuthorize("hasAuthority('" + CONTEST_UPDATE + "')")
    public Result updateContest(@RequestBody ContestDTO contestDTO) {
        log.info("修改比赛：{}", contestDTO);

        contestService.updateContest(contestDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除比赛")
    @PreAuthorize("hasAuthority('" + CONTEST_DELETE + "')")
    public Result deleteContest(@PathVariable Long id) {
        log.info("删除比赛：{}", id);

        contestService.deleteContest(id);
        return Result.success();
    }

    @PostMapping("/add-problem-to-contest")
    @Operation(summary = "添加题目到比赛")
    @PreAuthorize("hasAuthority('" + CONTEST_ADD_PROBLEM_TO_CONTEST + "')")
    public Result addProblemToContest(@RequestParam Long contestId, @RequestParam Long pid, @RequestParam String displayId) {
        log.info("添加题目到比赛：{}", contestId);

        contestService.addProblemToContest(contestId, pid, displayId);
        return Result.success();
    }

    @DeleteMapping("/remove-problem-from-contest")
    @Operation(summary = "从比赛中移除题目")
    @PreAuthorize("hasAuthority('" + CONTEST_DELETE + "')")
    public Result removeProblemFromContest(@RequestParam Long contestId, @RequestParam Integer pid) {
        log.info("从比赛移除题目: contestId={}, pid={}", contestId, pid);
        contestService.removeProblemFromContest(contestId, pid);
        return Result.success();
    }
}
