package com.example.Specialist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SubscriptionDto {

    private Long id;


    @Pattern(regexp = "^(?=.{1,64}@)[A-Za-z0-9\\+_-]+(\\.[A-Za-z0-9\\+_-]+)*@" + "[^-][A-Za-z0-9\\+-]+(\\.[A-Za-z0-9\\+-]+)*(\\.[A-Za-z]{2,})$", message = "Email must be like this  'username@domain.com'"  )
    @NotBlank(message = "Email is mandatory")
    private String email;

    private LocalDateTime createdDate;


}
