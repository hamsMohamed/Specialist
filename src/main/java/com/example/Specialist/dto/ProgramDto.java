package com.example.Specialist.dto;

import lombok.Data;

import java.util.List;

@Data
public class ProgramDto {

    private Long id;

    private String name;
    private String description;
    private  String location;
    private String duration;
    private String videoUrl;
    private  double price;
    private String picture;



    private List<ProgramStageDto> stages;     // array كامل
    private List<ProgramFormatDto> formats;


}
