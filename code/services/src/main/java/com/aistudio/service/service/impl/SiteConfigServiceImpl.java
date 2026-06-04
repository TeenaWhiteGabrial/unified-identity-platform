package com.aistudio.service.service.impl;

import com.aistudio.service.dto.request.SiteConfigUpdateRequest;
import com.aistudio.service.dto.response.SiteConfigVO;
import com.aistudio.service.entity.SiteConfig;
import com.aistudio.service.mapper.SiteConfigMapper;
import com.aistudio.service.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SiteConfigServiceImpl implements SiteConfigService {

    private static final Long DEFAULT_ID = 1L;

    private final SiteConfigMapper siteConfigMapper;

    @Override
    public SiteConfigVO getConfig() {
        SiteConfig config = siteConfigMapper.selectById(DEFAULT_ID);
        if (config == null) {
            config = createDefaultConfig();
        }
        SiteConfigVO vo = new SiteConfigVO();
        BeanUtils.copyProperties(config, vo);
        return vo;
    }

    @Override
    public void updateConfig(SiteConfigUpdateRequest request) {
        SiteConfig config = siteConfigMapper.selectById(DEFAULT_ID);
        if (config == null) {
            config = createDefaultConfig();
        }

        config.setSiteName(request.getSiteName());
        config.setSiteDescription(request.getSiteDescription());
        config.setLogoUrl(request.getLogoUrl());
        config.setIconUrl(request.getIconUrl());
        config.setFooterText(request.getFooterText());
        config.setFooterCopyright(request.getFooterCopyright());
        config.setFooterRecord(request.getFooterRecord());
        siteConfigMapper.updateById(config);
    }

    private SiteConfig createDefaultConfig() {
        SiteConfig config = new SiteConfig();
        config.setId(DEFAULT_ID);
        config.setSiteName("统一身份平台");
        config.setSiteDescription("统一身份与访问控制平台");
        config.setLogoUrl("/site-logo.svg");
        config.setIconUrl("/favicon.png");
        config.setFooterText("统一身份平台");
        config.setFooterCopyright("Copyright 2026");
        config.setFooterRecord("");
        siteConfigMapper.insert(config);
        return config;
    }
}
