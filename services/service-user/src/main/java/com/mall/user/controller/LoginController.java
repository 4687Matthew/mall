package com.mall.user.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.user.entity.User;
import com.mall.user.entity.vo.Login;
import com.mall.user.service.IUserService;
import com.mall.user.utils.PasswordUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@Tag(name = "LoginController")
@RestController
@RequestMapping()
public class LoginController {

    @Resource
    private IUserService userService;

    /* --------------------- 登录 --------------------- */
    @SaIgnore
    @PostMapping("/login")
    @Operation(summary = "登录")
    public Result<Map<String,String>> login(@Valid @RequestBody Login dto){
        User user = userService.getOne(
                Wrappers.<User>lambdaQuery().eq(User::getAccount, dto.getAccount()));

        if (user == null) {
            return Result.error(ResultCode.LOGIN_ERROR, "用户不存在");
        }

        // 验证密码
        String rawPwd = PasswordUtils.decrypt(user.getSlat(), user.getPassword());
        if (!dto.getPassword().equals(rawPwd)) {
            return Result.error(ResultCode.LOGIN_ERROR, "密码错误");
        }

        // Sa-Token 登录
        StpUtil.login(user.getId(), "pc");
        SaTokenInfo info = StpUtil.getTokenInfo();
        Map<String,String> map = Map.of(
                "tokenHead", info.tokenName,
                "token",     info.tokenValue);
        return Result.success("登录成功", map);
    }

    /* --------------------- 注册 --------------------- */
    @SaIgnore
    @PostMapping("/register")
    @Operation(summary = "注册")
    public Result<Map<String,String>> register(@Valid @RequestBody Login dto){
        // 账号唯一性前置校验
        long count = userService.count(
                Wrappers.<User>lambdaQuery().eq(User::getAccount, dto.getAccount()));
        if (count > 0) {
            return Result.error(ResultCode.PARAM_ERROR, "账号已存在");
        }

        User user = new User();
        user.setAccount(dto.getAccount());
        String salt = RandomUtil.randomString(16);
        user.setSlat(salt);
        user.setPassword(PasswordUtils.encrypt(salt, dto.getPassword()));

        if (!userService.save(user)) {
            return Result.error(ResultCode.SYSTEM_ERROR, "注册失败");
        }

        // Sa-Token 登录
        StpUtil.login(user.getId(), "pc");
        SaTokenInfo info = StpUtil.getTokenInfo();
        Map<String,String> map = Map.of(
                "tokenHead", info.tokenName,
                "token",     info.tokenValue);

        return Result.success(map);
    }

    @GetMapping("/logout")
    @Operation(summary = "登出")
    public Result<String> logout(){
        StpUtil.logout();
        return Result.success("登出成功");
    }

}
