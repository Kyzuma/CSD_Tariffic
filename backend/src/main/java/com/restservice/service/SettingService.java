package com.restservice.service;

import com.restservice.model.Setting;
import com.restservice.repository.SettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class SettingService {

    private final SettingRepository repository;

    public SettingService(SettingRepository repository) {
        this.repository = repository;
    }

    public Setting getByKey(String settingKey) {
        return repository.findBySettingKey(settingKey).orElse(null);
    }

    @Transactional
    public Setting updateOrCreate(String settingKey, String settingValue) {
        Optional<Setting> existingSetting = repository.findBySettingKey(settingKey);
        
        if (existingSetting.isPresent()) {
            Setting setting = existingSetting.get();
            setting.setSettingValue(settingValue);
            return repository.save(setting);
        } else {
            Setting newSetting = new Setting();
            newSetting.setSettingKey(settingKey);
            newSetting.setSettingValue(settingValue);
            return repository.save(newSetting);
        }
    }

    public Setting save(Setting setting) {
        return repository.save(setting);
    }
}

