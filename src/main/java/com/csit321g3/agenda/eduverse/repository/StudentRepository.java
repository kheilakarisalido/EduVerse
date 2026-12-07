package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}