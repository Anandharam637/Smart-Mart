package com.smartsupermarket.dto;

import java.util.Map;

public class SettingDto {
    private Map<String, String> settings;

    public SettingDto() {}

    public SettingDto(Map<String, String> settings) {
        this.settings = settings;
    }

    public Map<String, String> getSettings() {
        return settings;
    }

    public void setSettings(Map<String, String> settings) {
        this.settings = settings;
    }
}
