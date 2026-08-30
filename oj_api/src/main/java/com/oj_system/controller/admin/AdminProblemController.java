package com.oj_system.controller.admin;

import com.oj_system.pojo.dto.ProblemQueryDTO;
import com.oj_system.pojo.entity.Problem;
import com.oj_system.pojo.entity.ProblemTag;
import com.oj_system.pojo.entity.TestCase;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.result.Result;
import com.oj_system.pojo.vo.ProblemVO;
import com.oj_system.service.ProblemService;
import com.oj_system.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.oj_system.common.constant.PermissionConstants.*;

/**
 * @author zazhi
 * @date 2024/12/8
 * @description: 题目相关接口
 */
@RestController
@RequestMapping("/api/admin/problem")
@Slf4j
@Tag(name = "题目管理")
public class AdminProblemController {

    @Autowired
    ProblemService problemService;

    @Autowired
    TagService tagService;

    @PostMapping("/list")
    @Operation(summary = "管理员题目列表")
    @PreAuthorize("hasAuthority('" + PROBLEM_UPDATE + "')")
    public Result<PageResult<ProblemVO>> list(@RequestBody ProblemQueryDTO queryDTO) {
        return Result.success(problemService.pageForAdmin(queryDTO));
    }

    @PostMapping()
    @Operation(summary = "添加题目")
    @PreAuthorize("hasAuthority('" + PROBLEM_ADD + "')")
    public Result<Problem> addProblem(@RequestBody Problem problem) {
        log.info("添加题目：{}", problem);
        return Result.success(problemService.addProblem(problem));
    }

    @PutMapping()
    @Operation(summary = "修改题目基本信息")
    @PreAuthorize("hasAuthority('" + PROBLEM_UPDATE + "')")
    public Result update(@RequestBody Problem problem){
        log.info("修改题目：{}", problem);
        problemService.update(problem);
        return Result.success();
    }

    // 第51-58行，取消注释并修改
    @DeleteMapping("/{id}")
    @Operation(summary = "删除题目")
    @PreAuthorize("hasAuthority('" + PROBLEM_DELETE + "')")
    public Result delete(@PathVariable Long id){
        log.info("删除题目：{}", id);
        problemService.deleteProblemWithTags(id);
        return Result.success();
    }


    @PutMapping("/add-tag-to-problem")
    @Operation(summary = "为题目添加标签")
    @PreAuthorize("hasAuthority('" + PROBLEM_ADD_TAG + "')")
    public Result addTagToProblem(@RequestParam Long pid, @RequestParam Long tagId){
        log.info("添加标签到题目：{}, {}", pid, tagId);
        problemService.addTagToProblem(pid, tagId);
        return Result.success();
    }

    @DeleteMapping("/delete-tag-from-problem")
    @Operation(summary = "删除题目上的标签")
    @PreAuthorize("hasAuthority('" + PROBLEM_DELETE_TAG + "')")
    public Result deleteTagFromProblem(@RequestParam Long pid, @RequestParam Long tagId){
        log.info("删除题目{}上的标签：{}", pid, tagId);
        problemService.deleteTagFromProblem(pid, tagId);
        return Result.success();
    }

    @PostMapping("/add-test-case")
    @Operation(summary = "为题目添加测试用例")
    @PreAuthorize("hasAuthority('" + PROBLEM_ADD_TEST_CASE + "')")
    public Result<TestCase> addTestCase(@RequestBody TestCase testCase){
        log.info("添加测试用例：{}", testCase);
        return Result.success(problemService.addTestCase(testCase));
    }

    @DeleteMapping("/delete-test-case")
    @Operation(summary = "删除题目的测试用例")
    @PreAuthorize("hasAuthority('" + PROBLEM_DELETE_TEST_CASE + "')")
    public Result deleteTestCase(@RequestParam Long id){
        log.info("删除测试用例：{}", id);
        problemService.deleteTestCase(id);
        return Result.success();
    }




    @GetMapping("/tag/list")
    @Operation(summary = "获取所有标签")
    @PreAuthorize("hasAuthority('" + PROBLEM_TAG_ADD + "')")
    public Result<List<ProblemTag>> listTags() {
        return Result.success(tagService.list());
    }

    @PostMapping("/tag")
    @Operation(summary = "创建标签")
    @PreAuthorize("hasAuthority('" + PROBLEM_ADD_TAG + "')")
    public Result<ProblemTag> addTag(@RequestParam String name) {
        return Result.success(tagService.insert(name));
    }

    @DeleteMapping("/tag/{id}")
    @Operation(summary = "删除标签")
    @PreAuthorize("hasAuthority('" + PROBLEM_DELETE_TAG + "')")
    public Result deleteTag(@PathVariable Long id) {
        tagService.deletById(id);
        return Result.success();
    }
}