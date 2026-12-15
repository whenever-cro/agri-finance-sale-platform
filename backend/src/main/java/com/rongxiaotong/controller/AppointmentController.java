package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.AppointmentDTO;

/** Appointment控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 3 个接口。 */
@RestController
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    /**
     * 预约申请接口 —— POST /api/appointment（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/appointment")
    public Result<Object> appointment(@RequestBody(required = false) AppointmentDTO body) {
        return Result.ok(appointmentService.appointment(body));
    }

    /**
     * 预约确认接口 —— PUT /api/appointment/{id}/confirm（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/appointment/{id}/confirm")
    public Result<Object> updateAppointmentConfirm(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(appointmentService.updateAppointmentConfirm(id, body));
    }

    /**
     * 预约完成接口 —— PUT /api/appointment/{id}/complete（专家本人或管理员）
     */
    @PutMapping("/api/appointment/{id}/complete")
    public Result<Object> completeAppointment(@PathVariable("id") Long id) {
        return Result.ok(appointmentService.completeAppointment(id));
    }

    /**
     * 预约取消接口 —— PUT /api/appointment/{id}/cancel（预约农户本人或管理员）
     */
    @PutMapping("/api/appointment/{id}/cancel")
    public Result<Object> cancelAppointment(@PathVariable("id") Long id) {
        return Result.ok(appointmentService.cancelAppointment(id));
    }

    /**
     * 预约记录接口 —— GET /api/appointment（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/appointment")
    public Result<Object> listAppointment(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(appointmentService.listAppointment(query));
    }
}
