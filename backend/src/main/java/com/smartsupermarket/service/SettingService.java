package com.smartsupermarket.service;

import com.smartsupermarket.dto.SettingDto;
import com.smartsupermarket.entity.SystemSetting;
import com.smartsupermarket.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SettingService {

    private final SystemSettingRepository settingRepository;
    private final AuditLogService auditLogService;

    public SettingService(SystemSettingRepository settingRepository, AuditLogService auditLogService) {
        this.settingRepository = settingRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public SettingDto getAllSettings() {
        List<SystemSetting> list = settingRepository.findAll();
        Map<String, String> map = new HashMap<>();
        for (SystemSetting s : list) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return new SettingDto(map);
    }

    @Transactional(readOnly = true)
    public String getSetting(String key, String defaultValue) {
        return settingRepository.findBySettingKey(key)
                .map(SystemSetting::getSettingValue)
                .orElse(defaultValue);
    }

    @Transactional
    public SettingDto updateSettings(Map<String, String> settings, String username, String ipAddress) {
        for (Map.Entry<String, String> entry : settings.entrySet()) {
            SystemSetting setting = settingRepository.findBySettingKey(entry.getKey())
                    .orElseGet(() -> new SystemSetting(entry.getKey(), entry.getValue(), ""));
            setting.setSettingValue(entry.getValue());
            settingRepository.save(setting);
        }

        auditLogService.logAction(null, username, "SETTINGS_UPDATED", "SYSTEM", "CONFIG",
                "Updated system settings (" + settings.size() + " keys modified)", ipAddress);

        return getAllSettings();
    }
}
