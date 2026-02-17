package com.example.Specialist.entity;


import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "program")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private  String location;
    private String duration;
    private String videoUrl;
    private  double price;
    private String picture;

    @ElementCollection
    @CollectionTable(
            name = "program_stage",
            joinColumns = @JoinColumn(name = "program_id")
    )
    @OrderColumn(name = "stage_order")
    private List<ProgramStage> stages = new ArrayList<>();
    @ElementCollection
    @CollectionTable(
            name = "program_format",
            joinColumns = @JoinColumn(name = "program_id")
    )
    private List<ProgramFormat> formats = new ArrayList<>();
}
