package com.aistudio.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthorizationCodeTokenRequest {

    @NotBlank(message = "clientId不能为空")
    private String clientId;

    @NotBlank(message = "clientSecret不能为空")
    private String clientSecret;

    @NotBlank(message = "code不能为空")
    private String code;

    @NotBlank(message = "redirectUri不能为空")
    private String redirectUri;
}
