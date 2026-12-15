package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.AppointmentDTO;

/** Appointment服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface AppointmentService {

    /** 预约申请接口 —— POST /api/appointment */
    Object appointment(AppointmentDTO body);

    /** 预约确认接口 —— PUT /api/appointment/{id}/confirm */
    Object updateAppointmentConfirm(Long id, Map<String, Object> body);

    /** 预约完成接口 —— PUT /api/appointment/{id}/complete */
    Object completeAppointment(Long id);

    /** 预约取消接口 —— PUT /api/appointment/{id}/cancel */
    Object cancelAppointment(Long id);

    /** 预约记录接口 —— GET /api/appointment */
    Object listAppointment(Map<String, Object> query);
}
