package com.oj_system.controller.oj;

import com.oj_system.pojo.dto.UpdateEmailDTO;
import com.oj_system.pojo.dto.UserInfoDTO;
import com.oj_system.pojo.result.Result;
import com.oj_system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@Slf4j
@Tag(name = "用户相关接口")
public class UserController {

    @Autowired
    UserService userService;;

    @GetMapping("")
    @Operation(summary = "获取用户基本信息")
    public Result<UserInfoDTO> findUserInfo(){
        log.info("获取用户基本信息");
        return Result.success(userService.findUserInfo());
    }

    /**
     * 更新用户邮箱
     * @param updateEmailDTO
     * @return
     */
    @PutMapping("/email")
    @Operation(summary = "更新用户邮箱")
    public Result updateEmail(@RequestBody UpdateEmailDTO updateEmailDTO){
        log.info("更新用户邮箱");
        userService.updateEmail(updateEmailDTO);
        return Result.success();
    }

    @PutMapping("/avatar")
    @Operation(summary = "更新用户头像")
    public Result updateAvater(@RequestParam String avatarUrl){
        log.info("更新用户头像,{}",avatarUrl);
        userService.updateAvater(avatarUrl);
        return Result.success();
    }
}
