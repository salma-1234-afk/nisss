package com.example.demo.controller;

import com.example.demo.entity.Student;
import com.example.demo.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping
    public ResponseEntity<?> createStudent(@RequestBody Student student) {
        if (student == null) return ResponseEntity.badRequest().body("Student payload required");
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Name is required");
        }
        if (student.getPercentage() != null) {
            if (student.getPercentage() < 0 || student.getPercentage() > 100) {
                return ResponseEntity.badRequest().body("Percentage must be between 0 and 100");
            }
        }
        Student savedStudent = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> loginStudent(@RequestBody Student loginData) {
        if (loginData == null || loginData.getName() == null || loginData.getPercentage() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Name and percentage required for this login");
        }
        Optional<Student> student = studentRepository.findByNameAndPercentage(
            loginData.getName(), loginData.getPercentage());
        return student.map(ResponseEntity::ok)
        		.orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials"));
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Integer id) {
        return studentRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Integer id, @RequestBody Student updatedData) {
        if (updatedData == null) return ResponseEntity.badRequest().body("Payload required");
        if (updatedData.getName() != null && updatedData.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Name cannot be empty");
        }
        if (updatedData.getPercentage() != null) {
            if (updatedData.getPercentage() < 0 || updatedData.getPercentage() > 100) {
                return ResponseEntity.badRequest().body("Percentage must be between 0 and 100");
            }
        }
        return studentRepository.findById(id).map(student -> {
            if (updatedData.getName() != null) student.setName(updatedData.getName().trim());
            if (updatedData.getPercentage() != null) student.setPercentage(updatedData.getPercentage());
            Student saved = studentRepository.save(student);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Integer id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return ResponseEntity.ok("Student deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Student>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(studentRepository.findByNameContainingIgnoreCase(name));
    }
}
