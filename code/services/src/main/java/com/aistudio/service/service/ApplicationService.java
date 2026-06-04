package com.aistudio.service.service;

import com.aistudio.service.dto.request.ApplicationCreateRequest;
import com.aistudio.service.dto.response.ApplicationVO;
import com.aistudio.service.dto.response.MyApplicationVO;
import com.aistudio.service.entity.SysApplication;

import java.util.List;

public interface ApplicationService {

    List<ApplicationVO> listApplications();

    Long createApplication(ApplicationCreateRequest request);

    void updateApplication(Long id, ApplicationCreateRequest request);

    void updateApplicationStatus(Long id, Integer status);

    SysApplication getByClientId(String clientId);

    SysApplication getByAppCode(String appCode);

    List<MyApplicationVO> listAuthorizedApplications(Long userId);

    boolean userCanAccessApp(Long userId, String appCode);

    void ensureRedirectUriAllowed(SysApplication application, String redirectUri);
}
