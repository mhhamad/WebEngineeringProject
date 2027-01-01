package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.SystemSettings;

public interface SystemSettingsRepository extends JpaRepository<SystemSettings, Long> {
}
