package com.aistudio.service.service.impl;

import com.aistudio.service.common.exception.BusinessException;
import com.aistudio.service.dto.request.ApplicationCreateRequest;
import com.aistudio.service.dto.response.ApplicationVO;
import com.aistudio.service.dto.response.MyApplicationVO;
import com.aistudio.service.entity.SysApplication;
import com.aistudio.service.entity.SysRole;
import com.aistudio.service.mapper.SysApplicationMapper;
import com.aistudio.service.mapper.SysRoleMapper;
import com.aistudio.service.service.ApplicationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final SysApplicationMapper applicationMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public List<ApplicationVO> listApplications() {
        return applicationMapper.selectAllOrdered().stream().map(this::toVO).toList();
    }

    @Override
    public Long createApplication(ApplicationCreateRequest request) {
        populateGeneratedCredentials(request, null);
        ensureUnique(request, null);
        SysApplication entity = new SysApplication();
        applyRequest(entity, request);
        applicationMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateApplication(Long id, ApplicationCreateRequest request) {
        SysApplication entity = applicationMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(404, "应用不存在");
        }
        populateGeneratedCredentials(request, entity);
        ensureUnique(request, id);
        applyRequest(entity, request);
        applicationMapper.updateById(entity);
    }

    @Override
    public void updateApplicationStatus(Long id, Integer status) {
        SysApplication entity = applicationMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(404, "应用不存在");
        }
        entity.setStatus(status == null ? 1 : status);
        applicationMapper.updateById(entity);
    }

    @Override
    public SysApplication getByClientId(String clientId) {
        return applicationMapper.selectOne(new LambdaQueryWrapper<SysApplication>()
                .eq(SysApplication::getClientId, clientId));
    }

    @Override
    public SysApplication getByAppCode(String appCode) {
        return applicationMapper.selectOne(new LambdaQueryWrapper<SysApplication>()
                .eq(SysApplication::getAppCode, appCode));
    }

    @Override
    public List<MyApplicationVO> listAuthorizedApplications(Long userId) {
        List<SysRole> roles = roleMapper.selectByUserId(userId);
        Map<String, SysApplication> applications = new LinkedHashMap<>();
        for (SysRole role : roles) {
            if (!StringUtils.hasText(role.getAppCode())) continue;
            if ("CONSOLE".equalsIgnoreCase(role.getAppCode()) || "PLATFORM".equalsIgnoreCase(role.getRoleScope())) {
                continue;
            }
            SysApplication application = getByAppCode(role.getAppCode());
            if (application != null && application.getStatus() != null && application.getStatus() == 1) {
                applications.putIfAbsent(application.getAppCode(), application);
            }
        }
        return applications.values().stream()
                .map(app -> MyApplicationVO.builder()
                        .appCode(app.getAppCode())
                        .appName(app.getAppName())
                        .homepageUrl(app.getHomepageUrl())
                        .description(app.getDescription())
                        .clientId(app.getClientId())
                        .build())
                .toList();
    }

    @Override
    public boolean userCanAccessApp(Long userId, String appCode) {
        return roleMapper.selectByUserId(userId).stream()
                .anyMatch(role -> appCode.equalsIgnoreCase(role.getAppCode()));
    }

    @Override
    public void ensureRedirectUriAllowed(SysApplication application, String redirectUri) {
        List<String> allowed = splitRedirectUris(application.getRedirectUris());
        if (allowed.stream().noneMatch(uri -> uri.equalsIgnoreCase(redirectUri))) {
            throw new BusinessException(400, "回调地址不在应用白名单中");
        }
    }

    private ApplicationVO toVO(SysApplication application) {
        ApplicationVO vo = new ApplicationVO();
        BeanUtils.copyProperties(application, vo);
        return vo;
    }

    private void applyRequest(SysApplication entity, ApplicationCreateRequest request) {
        entity.setAppCode(request.getAppCode().trim().toUpperCase());
        entity.setAppName(request.getAppName().trim());
        entity.setClientId(request.getClientId().trim());
        entity.setClientSecret(request.getClientSecret().trim());
        entity.setRedirectUris(normalizeRedirectUris(request.getRedirectUris()));
        entity.setHomepageUrl(blankToNull(request.getHomepageUrl()));
        entity.setDescription(blankToNull(request.getDescription()));
        entity.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }

    private void ensureUnique(ApplicationCreateRequest request, Long excludeId) {
        LambdaQueryWrapper<SysApplication> appCodeQuery = new LambdaQueryWrapper<SysApplication>()
                .eq(SysApplication::getAppCode, request.getAppCode().trim().toUpperCase());
        if (excludeId != null) appCodeQuery.ne(SysApplication::getId, excludeId);
        if (applicationMapper.selectCount(appCodeQuery) > 0) {
            throw new BusinessException(400, "应用编码已存在");
        }

        LambdaQueryWrapper<SysApplication> clientIdQuery = new LambdaQueryWrapper<SysApplication>()
                .eq(SysApplication::getClientId, request.getClientId().trim());
        if (excludeId != null) clientIdQuery.ne(SysApplication::getId, excludeId);
        if (applicationMapper.selectCount(clientIdQuery) > 0) {
            throw new BusinessException(400, "客户端ID已存在");
        }
    }

    private void populateGeneratedCredentials(ApplicationCreateRequest request, SysApplication existing) {
        String existingClientId = existing == null ? null : existing.getClientId();
        String existingClientSecret = existing == null ? null : existing.getClientSecret();

        request.setClientId(resolveClientId(request.getAppCode(), existingClientId));
        request.setClientSecret(resolveClientSecret(existingClientSecret));
    }

    private String resolveClientId(String appCode, String existingClientId) {
        if (StringUtils.hasText(existingClientId)) {
            return existingClientId.trim();
        }
        String appCodeValue = appCode.trim().toLowerCase().replace('_', '-');
        String candidate;
        do {
            candidate = appCodeValue + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        } while (applicationMapper.selectCount(new LambdaQueryWrapper<SysApplication>()
                .eq(SysApplication::getClientId, candidate)) > 0);
        return candidate;
    }

    private String resolveClientSecret(String existingClientSecret) {
        if (StringUtils.hasText(existingClientSecret)) {
            return existingClientSecret.trim();
        }
        return UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
    }

    private String normalizeRedirectUris(String redirectUris) {
        List<String> values = splitRedirectUris(redirectUris);
        if (values.isEmpty()) {
            throw new BusinessException(400, "至少需要一个回调地址");
        }
        return String.join("\n", values);
    }

    private List<String> splitRedirectUris(String redirectUris) {
        return Arrays.stream((redirectUris == null ? "" : redirectUris).split("[\\n,]"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    private String blankToNull(String value) {
        if (!StringUtils.hasText(value)) return null;
        return value.trim();
    }
}
