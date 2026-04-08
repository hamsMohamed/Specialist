package com.example.Specialist.entity;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Entity

@Table(name = "service")
public class Services {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    private String name;
    @Column(name = "description", length = 3000)
    private String description;
    private String backgroundPicture;
    private String icon;
    private Integer price;


}
