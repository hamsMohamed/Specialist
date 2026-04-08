package com.example.Specialist.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramStage {

    @Column(nullable = false)
    private String name;
    private String icon;
    @Column(name = "description", length = 3000)
    private String description;
    private Integer orderIndex;

}
