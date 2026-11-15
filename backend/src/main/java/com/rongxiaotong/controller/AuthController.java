package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.RegisterDTO;
import com.rongxiaotong.dto.LoginDTO;

/** Auth控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 4 个接口。 */
@RestController
public class AuthController {

    @Resource
    private AuthService authService;

    /**
     * 用户注册接口 —— POST /api/auth/register（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/auth/register")
    public Result<Object> register(@RequestBody(required = false) RegisterDTO body) {
        return Result.ok(authService.register(body));
    }

    /**
     * 用户登录接口 —— POST /api/auth/login（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/auth/login")
    public Result<Object> login(@RequestBody(required = false) LoginDTO body) {
        return Result.ok(authService.login(body));
    }

    /**
     * 用户登出接口 —— POST /api/auth/logout（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/auth/logout")
    public Result<Object> logout(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(authService.logout(body));
    }

    /**
     * 令牌刷新接口 —— POST /api/auth/refresh（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/auth/refresh")
    public Result<Object> refresh(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(authService.refresh(body));
    }
}
