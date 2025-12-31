package com.example.lockmicroservice.controller;

import com.example.lockmicroservice.dto.StudentRequest;
import com.example.lockmicroservice.model.Student;
import com.example.lockmicroservice.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StudentController {
    private final StudentRepository studentRepository;
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/students")
    private void saveStudent(@RequestBody StudentRequest studentDto){
        Student newStudent=Student.builder()
                .firstname(studentDto.getFirstname())
                .lastname(studentDto.getLastname())
                .email(studentDto.getEmail()).build();
        System.out.println(newStudent.toString());
        studentRepository.save(newStudent);
    }

}
