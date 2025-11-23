package com.example.demo.repository;

import com.example.demo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    Optional<Student> findByNameAndPercentage(String name, Double percentage);
    List<Student> findByNameContainingIgnoreCase(String name);
}
