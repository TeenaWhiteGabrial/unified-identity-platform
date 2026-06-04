package com.aistudio.service.dto.response;

import lombok.Data;

@Data
public class ApplicationVO {

    private Long id;
    private String appCode;
    private String appName;
    private String clientId;
    private String clientSecret;
    private String redirectUris;
    private String homepageUrl;
    private String description;
    private Integer status;
}
