package com.aistudio.service.service;

import com.aistudio.service.dto.request.LoginRequest;
import com.aistudio.service.dto.request.ApplicationAuthorizeRequest;
import com.aistudio.service.dto.request.AuthorizationCodeTokenRequest;
import com.aistudio.service.dto.response.AuthorizeInitVO;
import com.aistudio.service.dto.response.AuthorizationCodeExchangeVO;
import com.aistudio.service.dto.response.CaptchaResponse;
import com.aistudio.service.dto.response.LoginResponse;
import com.aistudio.service.dto.response.MyApplicationVO;
import com.aistudio.service.dto.response.TokenResponse;
import com.aistudio.service.dto.response.UserInfoResponse;

import java.util.List;

public interface AuthService {

    CaptchaResponse getCaptcha();

    LoginResponse login(LoginRequest request);

    TokenResponse getToken(LoginRequest request);

    UserInfoResponse getUserInfo(Long userId);

    AuthorizeInitVO prepareAuthorize(Long userId, ApplicationAuthorizeRequest request);

    String buildAuthorizeRedirect(Long userId, ApplicationAuthorizeRequest request);

    AuthorizationCodeExchangeVO exchangeCode(AuthorizationCodeTokenRequest request);

    List<MyApplicationVO> getMyApplications(Long userId);
}
