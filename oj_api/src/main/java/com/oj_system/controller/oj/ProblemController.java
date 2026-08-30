package com.oj_system.controller.oj;

import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.TestCase;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.result.Result;
import com.oj_system.pojo.vo.ProblemInfoVO;
import com.oj_system.pojo.vo.ProblemVO;
import com.oj_system.service.ProblemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.oj_system.common.constant.PermissionConstants.PROBLEM_ADD_TEST_CASE;

/**
 * @author zazhi
 * @date 2024/11/6
 * @description: 题目相关接口
 */
@RestController
@RequestMapping("/api/problem")
@Validated
@Slf4j
@Tag(name = "题目相关接口")
public class ProblemController {

    @Autowired
    ProblemService problemService;

    @PostMapping("/list")
    @Operation(summary = "题目条件分页查询")
    public Result<PageResult<ProblemVO>> list(@RequestBody ProblemQueryDTO problemQueryDTO){
        log.info("分页查询题目，{}", problemQueryDTO);
        return Result.success(problemService.page(problemQueryDTO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看题目详细信息")
    public Result<ProblemInfoVO> getProblemInfo(@PathVariable Integer id){
        log.info("查看题目：{}", id);
        return Result.success(problemService.getProblemInfo(id));
    }

    @GetMapping("/test-cases")
    @Operation(summary = "获取题目的测试用例")
    @PreAuthorize("hasAuthority('" + PROBLEM_ADD_TEST_CASE + "')")
    public Result<List<TestCase>> getTestCases(@RequestParam Integer pid){
        log.info("获取题目{}的测试用例", pid);
        return Result.success(problemService.getTestCases(pid));
    }


}
