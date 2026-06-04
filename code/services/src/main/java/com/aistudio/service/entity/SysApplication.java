package com.aistudio.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_application")
public class SysApplication {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String appCode;
    private String appName;
    private String clientId;
    private String clientSecret;
    private String redirectUris;
    private String homepageUrl;
    private String description;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
