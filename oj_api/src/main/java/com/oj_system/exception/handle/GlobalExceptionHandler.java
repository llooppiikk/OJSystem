package com.oj_system.exception.handle;

import com.oj_system.exception.model.AuthException;
import com.oj_system.exception.model.BizException;
import com.oj_system.exception.model.VerificationCodeException;
import com.oj_system.pojo.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidationException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("请求参数校验失败: {}", msg);
        return Result.error(msg);
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BizException.class)
    public Result handleBizException(BizException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 处理验证码异常（验证码错误或过期）
     */
    @ExceptionHandler(VerificationCodeException.class)
    public Result handleVerificationCodeException(VerificationCodeException e) {
        log.warn("验证码异常: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 处理认证异常
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(AuthException.class)
    public Result handleAuthException(AuthException e) {
        log.warn("认证异常: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 处理未认证异常
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public Result handleAuthenticationException(AuthenticationCredentialsNotFoundException e) {
        log.warn("未认证: {}", e.getMessage());
        return Result.error("未认证，请重新登录");
    }

    /**
     * 处理无权限异常
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public Result handleAccessDeniedException(AccessDeniedException e) {
        log.warn("无权限: {}", e.getMessage());
        return Result.error("无权访问");
    }

    /**
     * 处理其他未知异常
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统异常，请联系管理员");
    }
}
