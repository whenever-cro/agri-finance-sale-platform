package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/** User控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 4 个接口。 */
@RestController
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 个人信息查看接口 —— GET /api/user/profile（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/user/profile")
    public Result<Object> listUserProfile(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(userService.listUserProfile(query));
    }

    /**
     * 个人信息修改接口 —— PUT /api/user/profile（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/user/profile")
    public Result<Object> updateUserProfile(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(userService.updateUserProfile(body));
    }

    /**
     * 实名认证提交接口 —— POST /api/user/verify（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/user/verify")
    public Result<Object> verify(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(userService.verify(body));
    }

    /**
     * 密码修改接口 —— PUT /api/user/password（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/user/password")
    public Result<Object> updateUserPassword(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(userService.updateUserPassword(body));
    }
}
