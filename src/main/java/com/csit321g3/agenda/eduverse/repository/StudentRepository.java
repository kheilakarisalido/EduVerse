package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findTop10ByOrderByCoinBalanceDescDailyStreakCountDesc();

    List<Student> findAllByOrderByExperienceDesc();

    Optional<Student> findByEmailIgnoreCase(String email);
}