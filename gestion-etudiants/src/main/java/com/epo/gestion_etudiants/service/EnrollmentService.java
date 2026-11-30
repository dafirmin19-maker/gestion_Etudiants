package com.epo.gestion_etudiants.service;

import com.epo.gestion_etudiants.model.Course;
import com.epo.gestion_etudiants.model.Enrollment;
import com.epo.gestion_etudiants.model.Student;
import com.epo.gestion_etudiants.repository.CourseRepository;
import com.epo.gestion_etudiants.repository.EnrollmentRepository;
import com.epo.gestion_etudiants.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public List<Enrollment> findAll() {
        return enrollmentRepository.findAll();
    }

    public List<Enrollment> findByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Étudiant introuvable : " + studentId);
        }
        return enrollmentRepository.findByStudentId(studentId);
    }

    public Enrollment create(Enrollment data) {
        if (data.getStudent() == null || data.getStudent().getId() == null
                || data.getCourse() == null || data.getCourse().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Il faut envoyer l'id de l'étudiant et l'id du cours");
        }

        Student student = studentRepository.findById(data.getStudent().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Étudiant introuvable"));
        Course course = courseRepository.findById(data.getCourse().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cours introuvable"));

        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cet étudiant est déjà inscrit à ce cours");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollmentDate(
                data.getEnrollmentDate() != null ? data.getEnrollmentDate() : LocalDate.now());
        return enrollmentRepository.save(enrollment);
    }

    public void delete(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Inscription introuvable : " + id);
        }
        enrollmentRepository.deleteById(id);
    }
}