package com.example.Specialist.dto;


import lombok.Data;


import javax.persistence.Column;

@Data
public class ProgramStageDto {

    @Column(nullable = false)
    private String name;

    private String description;
    private String icon;
    private Integer orderIndex;
}
