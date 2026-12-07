package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Campus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampusRepository extends JpaRepository<Campus, Long> {
    Optional<Campus> findByDomainIgnoreCase(String domain);
}