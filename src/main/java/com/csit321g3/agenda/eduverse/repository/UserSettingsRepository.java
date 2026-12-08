package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {
}
