package com.example.Specialist.dto;

import com.example.Specialist.entity.HookQuestion;
import com.example.Specialist.entity.ProgramAdvantage;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProgramDto {

    private Long id;

    private String name;
    private String description;
    private  String location;
    private String duration;
    private String videoUrl;
    private  Integer price;
    private String backgroundPicture;



    private List<ProgramStageDto> stages;     // array كامل
    private List<ProgramFormatDto> formats;
    private List<HookQuestionDto> hookQuestionList;
    private List<ProgramAdvantageDto> programAdvantageList;


}
