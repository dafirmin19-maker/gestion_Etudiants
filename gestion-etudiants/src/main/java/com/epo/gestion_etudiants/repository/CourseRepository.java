package com.epo.gestion_etudiants.repository;

import com.epo.gestion_etudiants.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}