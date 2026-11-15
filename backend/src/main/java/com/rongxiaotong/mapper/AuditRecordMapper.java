package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.AuditRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 审核记录表 —— 主表 audit_record。SQL 见 resources/mapper/AuditRecordMapper.xml。 */
public interface AuditRecordMapper {

    AuditRecord selectById(@Param("id") Long id);

    List<AuditRecord> selectAll();

    int insert(AuditRecord entity);

    int updateById(AuditRecord entity);

    int deleteById(@Param("id") Long id);
}
