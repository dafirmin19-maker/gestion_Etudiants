package com.epo.gestion_etudiants.repository;

import com.epo.gestion_etudiants.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);
}
