package com.aistudio.service.mapper;

import com.aistudio.service.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    @Select("""
            SELECT r.*
            FROM sys_role r
            INNER JOIN sys_user_role ur ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY r.id ASC
            """)
    List<SysRole> selectByUserId(Long userId);

    @Select("""
            SELECT *
            FROM sys_role
            WHERE app_code = #{appCode}
            ORDER BY id ASC
            """)
    List<SysRole> selectByAppCode(String appCode);
}
