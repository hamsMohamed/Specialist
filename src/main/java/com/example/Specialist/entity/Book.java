package com.example.Specialist.entity;

import javax.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "appointment")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


}
