package com.aistudio.service.mapper;

import com.aistudio.service.entity.SysApplication;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysApplicationMapper extends BaseMapper<SysApplication> {

    @Select("""
            SELECT *
            FROM sys_application
            ORDER BY status DESC, id ASC
            """)
    List<SysApplication> selectAllOrdered();
}
