package com.oj_system.controller.oj;

import com.oj_system.pojo.dto.JudgeDTO;
import com.oj_system.pojo.dto.SubmissionQueryDTO;
import com.oj_system.pojo.dto.TestSampleDTO;
import com.oj_system.pojo.result.PageResult;
import com.oj_system.pojo.result.Result;
import com.oj_system.pojo.vo.SubmissionInfoVO;
import com.oj_system.pojo.vo.SubmissionPageVO;
import com.oj_system.pojo.vo.TestSampleResultVO;
import com.oj_system.service.JudgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static com.oj_system.common.constant.PermissionConstants.SUBMISSION_CREATE;

/**
 * @author
 * @date 2025/11/12
 * @description: 判题模块接口
 */
@RestController
@RequestMapping("/api/judge")
@Slf4j
@Tag(name = "判题模块接口")
public class JudgeController {

    @Autowired
    JudgeService judgeService;

    @PreAuthorize("hasAuthority('" + SUBMISSION_CREATE + "')")
    @PostMapping("/submit")
    @Operation(summary = "提交代码")
    public Result<Long> submitCode(@RequestBody @Validated JudgeDTO JudgeDTO) {
        return Result.success(judgeService.submitCode(JudgeDTO));
    }

    @GetMapping("/submission/{submitId}")
    @Operation(summary = "获取提交记录详情")
    public Result<SubmissionInfoVO> getSubmissionInfo(@PathVariable Long submitId) {
        return Result.success(judgeService.getSubmissionInfo(submitId));
    }

    @PostMapping("/submission")
    @Operation(summary = "获取提交记录")
    public Result<PageResult<SubmissionPageVO>> getSubmissions(@RequestBody SubmissionQueryDTO submissionQueryDTO) {
        return Result.success(judgeService.getSubmissionsByPage(submissionQueryDTO));
    }

    @PreAuthorize("hasAuthority('" + SUBMISSION_CREATE + "')")
    @PostMapping("/test-sample")
    @Operation(summary = "测试示例用例", description = "仅使用示例测试用例进行快速验证")
    public Result<TestSampleResultVO> testSample(@RequestBody @Validated TestSampleDTO testSampleDTO) {
        return Result.success(judgeService.testSample(testSampleDTO));
    }

}
