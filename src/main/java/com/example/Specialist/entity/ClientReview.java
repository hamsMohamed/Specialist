package com.example.Specialist.entity;


import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "client_review")
public class ClientReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventName;

    private String Video;
}
