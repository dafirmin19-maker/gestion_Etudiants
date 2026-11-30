package com.epo.gestion_etudiants.service;

import com.epo.gestion_etudiants.model.Student;
import com.epo.gestion_etudiants.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Étudiant introuvable : " + id));
    }

    public Student create(Student data) {
        validate(data);
        if (studentRepository.existsByEmail(data.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet email existe déjà");
        }
        data.setId(null);
        return studentRepository.save(data);
    }

    public Student update(Long id, Student data) {
        validate(data);
        Student student = findById(id);
        if (!student.getEmail().equals(data.getEmail())
                && studentRepository.existsByEmail(data.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet email existe déjà");
        }
        student.setFirstName(data.getFirstName());
        student.setLastName(data.getLastName());
        student.setEmail(data.getEmail());
        return studentRepository.save(student);
    }

    public void delete(Long id) {
        findById(id);
        studentRepository.deleteById(id);
    }

    private void validate(Student s) {
        if (isBlank(s.getFirstName()) || isBlank(s.getLastName())
                || isBlank(s.getEmail()) || !s.getEmail().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le prénom, le nom et un email valide sont obligatoires");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}