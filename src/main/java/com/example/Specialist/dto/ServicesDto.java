package com.example.Specialist.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ServicesDto {

    private Long id;

    private String name;
    private String description;
    private Integer price;
    private String backgroundPicture;
    private String icon;




}
