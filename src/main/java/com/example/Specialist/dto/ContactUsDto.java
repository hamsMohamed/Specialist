package com.example.Specialist.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ContactUsDto {

    private Long id;

    private String name;
    private String email;
    private String serviceName;
    private String phone;
    private  String message;
    private ServicesDto services;
    private LocalDateTime createdDate;
}
