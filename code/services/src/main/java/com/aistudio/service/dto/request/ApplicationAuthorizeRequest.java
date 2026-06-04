package com.aistudio.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplicationAuthorizeRequest {

    @NotBlank(message = "clientId不能为空")
    private String clientId;

    @NotBlank(message = "redirectUri不能为空")
    private String redirectUri;

    private String state;
    private String targetApp;
}
