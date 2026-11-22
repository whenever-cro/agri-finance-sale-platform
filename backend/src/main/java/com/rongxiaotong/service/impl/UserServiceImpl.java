package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.QueryUtil;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.security.PasswordUtil;
import com.rongxiaotong.security.UserContext;
import com.rongxiaotong.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** 用户与权限模块：个人资料、实名认证、密码修改。 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public Object listUserProfile(Map<String, Object> query) {
        return AuthServiceImpl.view(current());
    }

    @Override
    public Object updateUserProfile(Map<String, Object> body) {
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "修改内容不能为空");
        }
        SysUser user = current();
        String realName = QueryUtil.str(body, "realName");
        String phone = QueryUtil.str(body, "phone");
        String region = QueryUtil.str(body, "region");
        String avatar = QueryUtil.str(body, "avatar");
        Integer scaleLevel = QueryUtil.integer(body, "scaleLevel", null);
        if (realName != null) {
            user.setRealName(realName);
        }
        if (phone != null) {
            user.setPhone(phone);
        }
        if (region != null) {
            user.setRegion(region);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        if (scaleLevel != null) {
            user.setScaleLevel(scaleLevel);
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return AuthServiceImpl.view(user);
    }

    @Override
    public Object verify(Map<String, Object> body) {
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "认证信息不能为空");
        }
        String realName = QueryUtil.str(body, "realName");
        String idCard = QueryUtil.str(body, "idCard");
        if (realName == null || idCard == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请填写真实姓名与身份证号");
        }
        if (idCard.length() < 8) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "身份证号格式不正确");
        }
        SysUser user = current();
        user.setRealName(realName);
        user.setIdCard(maskIdCard(idCard));
        user.setVerifyStatus(1);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        Map<String, Object> out = AuthServiceImpl.view(user);
        out.put("message", "实名认证资料已提交，等待审核");
        return out;
    }

    @Override
    public Object updateUserPassword(Map<String, Object> body) {
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请求内容不能为空");
        }
        String oldPassword = QueryUtil.str(body, "oldPassword");
        String newPassword = QueryUtil.str(body, "newPassword");
        if (oldPassword == null || newPassword == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请填写原密码与新密码");
        }
        if (newPassword.length() < 6 || newPassword.length() > 64) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "新密码长度需为 6~64 位");
        }
        SysUser user = current();
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原密码不正确");
        }
        user.setPassword(PasswordUtil.hash(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("message", "密码修改成功");
        return out;
    }

    private SysUser current() {
        Long id = UserContext.getUserId();
        if (id == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private String maskIdCard(String id) {
        String s = id.trim();
        return s.substring(0, 6) + "********" + s.substring(s.length() - 4);
    }
}
