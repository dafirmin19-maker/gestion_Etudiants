package com.epo.gestion_etudiants.service;

import com.epo.gestion_etudiants.model.Course;
import com.epo.gestion_etudiants.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cours introuvable : " + id));
    }

    public Course create(Course data) {
        validate(data);
        data.setId(null);
        return courseRepository.save(data);
    }

    public Course update(Long id, Course data) {
        validate(data);
        Course course = findById(id);
        course.setTitle(data.getTitle());
        course.setDescription(data.getDescription());
        course.setCredits(data.getCredits());
        return courseRepository.save(course);
    }

    public void delete(Long id) {
        findById(id);
        courseRepository.deleteById(id);
    }

    private void validate(Course c) {
        if (c.getTitle() == null || c.getTitle().isBlank()
                || c.getCredits() == null || c.getCredits() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le titre et un nombre de crédits positif sont obligatoires");
        }
    }
}