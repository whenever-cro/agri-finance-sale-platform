package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Notice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 公告表 —— 主表 notice。SQL 见 resources/mapper/NoticeMapper.xml。 */
public interface NoticeMapper {

    Notice selectById(@Param("id") Long id);

    List<Notice> selectAll();

    List<Notice> selectPublished(@Param("offset") int offset, @Param("size") int size);

    long countPublished();

    int insert(Notice entity);

    int updateById(Notice entity);

    int deleteById(@Param("id") Long id);
}
