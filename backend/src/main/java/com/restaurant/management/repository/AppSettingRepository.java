package com.restaurant.management.repository;

import com.restaurant.management.domain.AppSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppSettingRepository extends JpaRepository<AppSetting, Integer> {
}
