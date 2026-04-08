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
public class ProgramAdvantage {
    private String name;
    @Column(name = "description", length = 3000)
    private  String description;
    @Column(name = "icon", length = 500)
    private String icon;

}
