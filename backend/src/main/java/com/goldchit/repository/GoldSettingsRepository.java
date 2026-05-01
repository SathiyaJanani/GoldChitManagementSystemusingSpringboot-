package com.goldchit.repository;

import com.goldchit.model.GoldSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoldSettingsRepository extends JpaRepository<GoldSettings, Long> {
}
