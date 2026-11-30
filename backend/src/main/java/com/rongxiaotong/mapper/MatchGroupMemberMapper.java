package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.MatchGroupMember;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 联合组成员表 —— 主表 match_group_member。SQL 见 resources/mapper/MatchGroupMemberMapper.xml。 */
public interface MatchGroupMemberMapper {

    MatchGroupMember selectById(@Param("id") Long id);

    List<MatchGroupMember> selectAll();

    int insert(MatchGroupMember entity);

    int updateById(MatchGroupMember entity);

    int deleteById(@Param("id") Long id);
}
