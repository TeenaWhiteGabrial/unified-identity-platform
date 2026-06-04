package com.aistudio.service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthorizeInitVO {

    private boolean loggedIn;
    private boolean authorized;
    private String clientId;
    private String appCode;
    private String appName;
    private String redirectUri;
    private String state;
    private String redirectUrl;
    private String message;
}
