package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.AppointmentMapper;
import com.rongxiaotong.service.AppointmentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.AppointmentDTO;

/** Appointment服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;

    @Override
    public Object appointment(AppointmentDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AppointmentMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【预约申请接口】待实现");
    }

    @Override
    public Object updateAppointmentConfirm(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AppointmentMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【预约确认接口】待实现");
    }

    @Override
    public Object listAppointment(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AppointmentMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【预约记录接口】待实现");
    }
}
