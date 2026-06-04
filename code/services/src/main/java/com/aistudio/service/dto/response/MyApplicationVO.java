package com.aistudio.service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MyApplicationVO {

    private String appCode;
    private String appName;
    private String homepageUrl;
    private String description;
    private String clientId;
}
