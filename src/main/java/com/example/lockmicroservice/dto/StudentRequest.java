package com.example.lockmicroservice.dto;

import lombok.Data;

@Data
public class StudentRequest {
    private String firstname;
    private String lastname;
    private String email;
}
