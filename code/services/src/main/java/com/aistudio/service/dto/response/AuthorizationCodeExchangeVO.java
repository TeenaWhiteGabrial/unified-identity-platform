package com.aistudio.service.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AuthorizationCodeExchangeVO {

    private String accessToken;
    private Long userId;
    private String username;
    private String realName;
    private String appCode;
    private List<String> roles;
}
