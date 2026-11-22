package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 用户表 —— 主表 sys_user。SQL 见 resources/mapper/UserMapper.xml。 */
public interface UserMapper {

    SysUser selectById(@Param("id") Long id);

    SysUser selectByUsername(@Param("username") String username);

    List<SysUser> selectAll();

    int insert(SysUser entity);

    int updateById(SysUser entity);

    int deleteById(@Param("id") Long id);
}
