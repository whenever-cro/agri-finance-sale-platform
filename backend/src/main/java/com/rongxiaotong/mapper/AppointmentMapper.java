package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Appointment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 预约表 —— 主表 appointment。SQL 见 resources/mapper/AppointmentMapper.xml。 */
public interface AppointmentMapper {

    Appointment selectById(@Param("id") Long id);

    List<Appointment> selectAll();

    int insert(Appointment entity);

    int updateById(Appointment entity);

    int deleteById(@Param("id") Long id);
}
