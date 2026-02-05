package com.mall.common.satoken.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@Hidden
@RestControllerAdvice
public class GlobalException {

    // 未登录异常
    @ExceptionHandler(value = NotLoginException.class)
    public Result<StringBuffer> handle(NotLoginException e, HttpServletRequest request) {
        String tokenName = request.getHeader(StpUtil.getTokenName());
        if(StrUtil.isBlank(tokenName)){
            return Result.error(ResultCode.LOGIN_ERROR,"Token不存在",request.getRequestURL());
        }
        log.error("Sa-Token权限异常 --- url: {}",request.getRequestURL() ,e);
        return Result.error(ResultCode.LOGIN_ERROR,e.getMessage(),request.getRequestURL());
    }

    // 无权限异常
    @ExceptionHandler(value = NotPermissionException.class)
    public Result<StringBuffer> handle(NotPermissionException e, HttpServletRequest request) {
        log.error("Sa-Token权限异常 --- url: {}",request.getRequestURL() ,e);
        return Result.error(ResultCode.PERMISSION_ERROR,e.getMessage(),request.getRequestURL());
    }

    // 无角色异常
    @ExceptionHandler(value = NotRoleException.class)
    public Result<StringBuffer> handle(NotRoleException e, HttpServletRequest request) {
        log.error("Sa-Token权限异常 --- url: {}",request.getRequestURL() ,e);
        return Result.error(ResultCode.PERMISSION_ERROR,e.getMessage(),request.getRequestURL());
    }

}
