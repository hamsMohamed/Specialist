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
    @Column(name = "description", length = 3000)
    private String description;
    private  String location;
    private String duration;
    private String videoUrl;
    private  Integer price;
    private String backgroundPicture;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id")
    private List<ProgramFormat> formats = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "program_stage",
            joinColumns = @JoinColumn(name = "program_id")
    )
    @OrderColumn(name = "stage_order")
    private List<ProgramStage> stages = new ArrayList<>();


    @ElementCollection
    @CollectionTable(
            name = "hook_question",
            joinColumns = @JoinColumn(name = "program_id")
    )
    private List<HookQuestion> hookQuestionList = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "program_advantage",
            joinColumns = @JoinColumn(name = "program_id")
    )
    private List<ProgramAdvantage> programAdvantageList = new ArrayList<>();
}
