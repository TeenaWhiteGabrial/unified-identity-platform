package com.aistudio.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplicationCreateRequest {

    @NotBlank(message = "应用编码不能为空")
    @Size(max = 50, message = "应用编码不能超过 50 个字符")
    private String appCode;

    @NotBlank(message = "应用名称不能为空")
    @Size(max = 100, message = "应用名称不能超过 100 个字符")
    private String appName;

    @Size(max = 100, message = "客户端ID不能超过 100 个字符")
    private String clientId;

    @Size(max = 100, message = "客户端密钥不能超过 100 个字符")
    private String clientSecret;

    @NotBlank(message = "回调地址不能为空")
    private String redirectUris;

    @Size(max = 500, message = "首页地址不能超过 500 个字符")
    private String homepageUrl;

    @Size(max = 500, message = "描述不能超过 500 个字符")
    private String description;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
