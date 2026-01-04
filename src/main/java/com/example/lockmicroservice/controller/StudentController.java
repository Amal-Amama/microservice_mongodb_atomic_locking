package com.example.lockmicroservice.controller;

import com.example.lockmicroservice.model.Student;
import com.example.lockmicroservice.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StudentController {
    private final StudentRepository studentRepository;
    @PostMapping("/students")
    public void addStudent(@RequestBody Student student){
        studentRepository.save(student);
    }
}
