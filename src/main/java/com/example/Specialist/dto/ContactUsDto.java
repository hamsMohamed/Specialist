package com.example.Specialist.dto;

import lombok.Data;

@Data
public class ContactUsDto {

    private Long id;

    private String name;
    private String email;
    private String phone;
    private  String message;
    private ServicesDto services;
}
