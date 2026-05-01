package com.goldchit.service;

import com.goldchit.model.GoldSettings;
import com.goldchit.repository.GoldSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class GoldSettingsService {

    @Autowired
    private GoldSettingsRepository goldSettingsRepository;

    public GoldSettings getLatestSettings() {
        List<GoldSettings> all = goldSettingsRepository.findAll();
        if (all.isEmpty()) {
            GoldSettings defaultSettings = new GoldSettings();
            defaultSettings.setGoldRatePerGram(5000.0);
            defaultSettings.setMakingChargePercentage(2.5);
            defaultSettings.setMeltingLossPercentage(1.0);
            defaultSettings.setLastUpdated(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
            defaultSettings.setUpdatedBy("System");
            return goldSettingsRepository.save(defaultSettings);
        }
        return all.get(all.size() - 1);
    }

    public GoldSettings updateSettings(GoldSettings settings) {
        settings.setLastUpdated(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        return goldSettingsRepository.save(settings);
    }

    public List<GoldSettings> getHistory() {
        return goldSettingsRepository.findAll();
    }
}
