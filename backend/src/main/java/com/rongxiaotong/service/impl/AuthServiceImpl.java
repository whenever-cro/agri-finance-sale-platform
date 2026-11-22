package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.QueryUtil;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.LoginDTO;
import com.rongxiaotong.dto.RegisterDTO;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.security.JwtUtil;
import com.rongxiaotong.security.PasswordUtil;
import com.rongxiaotong.security.UserContext;
import com.rongxiaotong.service.AuthService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** 用户与权限模块：注册、登录、登出、令牌刷新（BCrypt + JWT + MySQL）。 */
@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public Object register(RegisterDTO body) {
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "注册信息不能为空");
        }
        String username = QueryUtil.trim(body.getUsername());
        String password = body.getPassword();
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "账号和密码不能为空");
        }
        if (username.length() < 3 || username.length() > 32) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "账号长度需为 3~32 位");
        }
        if (password.length() < 6 || password.length() > 64) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "密码长度需为 6~64 位");
        }
        if (userMapper.selectByUsername(username) != null) {
            throw new BusinessException(ResultCode.CONFLICT, "该账号已被注册");
        }
        int role = body.getRole() == null ? 1 : body.getRole();
        if (role != 1 && role != 2 && role != 3) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "注册角色只能是农户、投资方或合作方");
        }
        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole(role);
        user.setRealName(QueryUtil.trim(body.getRealName()));
        user.setPhone(QueryUtil.trim(body.getPhone()));
        user.setVerifyStatus(0);
        user.setStatus(1);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", user.getUserId());
        out.put("username", user.getUsername());
        out.put("role", user.getRole());
        out.put("realName", user.getRealName());
        return out;
    }

    @Override
    public Object login(LoginDTO body) {
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "登录信息不能为空");
        }
        String username = QueryUtil.trim(body.getUsername());
        String password = body.getPassword();
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "账号和密码不能为空");
        }
        SysUser user = userMapper.selectByUsername(username);
        if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generate(user.getUserId(), user.getUsername(), user.getRole());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("token", token);
        out.put("expiresIn", jwtUtil.getExpiration());
        out.put("user", view(user));
        return out;
    }

    @Override
    public Object logout(Map<String, Object> body) {
        // JWT 为无状态令牌，服务端不维护黑名单；前端清除本地令牌即完成登出。
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("message", "已退出登录，请清除本地令牌");
        return out;
    }

    @Override
    public Object refresh(Map<String, Object> body) {
        UserContext.UserInfo info = UserContext.get();
        if (info == null || info.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        String token = jwtUtil.generate(info.getUserId(), info.getUsername(), info.getRole());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("token", token);
        out.put("expiresIn", jwtUtil.getExpiration());
        return out;
    }

    /** 对外视图：剔除密码哈希、身份证原文等敏感字段。 */
    public static Map<String, Object> view(SysUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("userId", u.getUserId());
        m.put("username", u.getUsername());
        m.put("role", u.getRole());
        m.put("realName", u.getRealName());
        m.put("phone", u.getPhone());
        m.put("region", u.getRegion());
        m.put("scaleLevel", u.getScaleLevel());
        m.put("verifyStatus", u.getVerifyStatus());
        m.put("status", u.getStatus());
        m.put("avatar", u.getAvatar());
        m.put("createdAt", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
        return m;
    }
}
