package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.AppointmentDTO;
import com.rongxiaotong.entity.Appointment;
import com.rongxiaotong.entity.Expert;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.AppointmentMapper;
import com.rongxiaotong.mapper.ExpertMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.AppointmentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 专家预约：预约申请、专家确认/拒绝与预约记录查询。 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;
    @Resource
    private ExpertMapper expertMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Object appointment(AppointmentDTO body) {
        long uid = BizUtil.requireLogin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约内容不能为空");
        }
        if (body.getExpertId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请选择预约专家");
        }
        Expert expert = expertMapper.selectById(body.getExpertId());
        if (expert == null || !BizUtil.eq(expert.getStatus(), 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专家不存在或已停用");
        }
        LocalDateTime appointTime = body.getAppointTime();
        if (appointTime == null) {
            appointTime = LocalDateTime.now().plusDays(1);
        }
        if (appointTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约时间不能早于当前时间");
        }
        Appointment a = new Appointment();
        a.setFarmerId(uid);
        a.setExpertId(body.getExpertId());
        a.setAppointTime(appointTime);
        a.setTopic(body.getDescription());
        a.setStatus(0);
        a.setCreateTime(LocalDateTime.now());
        appointmentMapper.insert(a);
        return appointmentView(a);
    }

    @Override
    public Object updateAppointmentConfirm(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        Appointment a = requireAppointment(id);
        requireExpertOwner(a, uid);
        if (!BizUtil.eq(a.getStatus(), 0)) {
            throw new BusinessException(ResultCode.CONFLICT, "该预约已处理");
        }
        String raw = body == null ? null : BizUtil.str(body, "confirm");
        String statusStr = body == null ? null : BizUtil.str(body, "status");
        boolean reject = "false".equalsIgnoreCase(raw) || "0".equals(raw)
                || "2".equals(statusStr) || "reject".equalsIgnoreCase(raw);
        a.setStatus(reject ? 2 : 1);
        appointmentMapper.updateById(a);
        Map<String, Object> out = appointmentView(a);
        out.put("message", reject ? "预约已拒绝" : "预约已确认");
        return out;
    }

    @Override
    public Object completeAppointment(Long id) {
        long uid = BizUtil.requireLogin();
        Appointment a = requireAppointment(id);
        requireExpertOwner(a, uid);
        if (!BizUtil.eq(a.getStatus(), 1)) {
            throw new BusinessException(ResultCode.CONFLICT, "仅已确认的预约可标记完成");
        }
        a.setStatus(3);
        appointmentMapper.updateById(a);
        Map<String, Object> out = appointmentView(a);
        out.put("message", "预约已完成");
        return out;
    }

    @Override
    public Object cancelAppointment(Long id) {
        long uid = BizUtil.requireLogin();
        Appointment a = requireAppointment(id);
        if (!BizUtil.isAdmin() && !BizUtil.eq(a.getFarmerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅预约农户本人或管理员可取消预约");
        }
        if (!BizUtil.eq(a.getStatus(), 0) && !BizUtil.eq(a.getStatus(), 1)) {
            throw new BusinessException(ResultCode.CONFLICT, "该预约当前状态不可取消");
        }
        a.setStatus(4);
        appointmentMapper.updateById(a);
        Map<String, Object> out = appointmentView(a);
        out.put("message", "预约已取消");
        return out;
    }

    /** 仅被预约的专家本人或管理员可确认/完成预约。 */
    private void requireExpertOwner(Appointment a, long uid) {
        if (BizUtil.isAdmin() || isExpertOwner(a, uid)) {
            return;
        }
        throw new BusinessException(ResultCode.FORBIDDEN, "仅该预约的专家本人或管理员可处理");
    }

    @Override
    public Object listAppointment(Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        Integer status = BizUtil.integer(query, "status");
        List<Appointment> all = BizUtil.filter(appointmentMapper.selectAll(), a -> {
            boolean owner = BizUtil.isAdmin() || BizUtil.eq(a.getFarmerId(), uid) || isExpertOwner(a, uid);
            return owner && (status == null || BizUtil.eq(a.getStatus(), status));
        });
        all.sort(Comparator.comparing(Appointment::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, this::appointmentView);
    }

    private boolean isExpertOwner(Appointment a, long uid) {
        Expert e = a.getExpertId() == null ? null : expertMapper.selectById(a.getExpertId());
        return e != null && BizUtil.eq(e.getUserId(), uid);
    }

    private Appointment requireAppointment(Long id) {
        Appointment a = id == null ? null : appointmentMapper.selectById(id);
        if (a == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约不存在");
        }
        return a;
    }

    private Map<String, Object> appointmentView(Appointment a) {
        Expert e = a.getExpertId() == null ? null : expertMapper.selectById(a.getExpertId());
        SysUser u = userMapper.selectById(a.getFarmerId());
        int status = BizUtil.nvl(a.getStatus(), 0);
        String[] text = {"待确认", "已确认", "已拒绝", "已完成", "已取消"};
        return BizUtil.m("appointmentId", a.getAppointmentId(),
                "farmerId", a.getFarmerId(),
                "farmerName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                "expertId", a.getExpertId(), "expertName", e == null ? "平台专家" : e.getName(),
                "expertUserId", e == null ? null : e.getUserId(),
                "expertField", e == null ? null : e.getField(),
                "appointTime", BizUtil.ts(a.getAppointTime()), "topic", a.getTopic(),
                "status", status, "statusText", status >= 0 && status < text.length ? text[status] : "未知",
                "createTime", BizUtil.ts(a.getCreateTime()));
    }
}
