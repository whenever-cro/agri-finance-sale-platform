package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.MatchGroup;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 联合组表 —— 主表 match_group，另负责 match_group_member。SQL 见 resources/mapper/MatchGroupMapper.xml。 */
public interface MatchGroupMapper {

    MatchGroup selectById(@Param("id") Long id);

    List<MatchGroup> selectAll();

    int insert(MatchGroup entity);

    int updateById(MatchGroup entity);

    int deleteById(@Param("id") Long id);
}
