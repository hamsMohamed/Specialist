package com.example.Specialist.entity;

import com.example.Specialist.constant.ServiceType;
import javax.persistence.*;
import lombok.Data;

import java.time.ZonedDateTime;


@Data
@Entity
@Table(name = "appointment")
public class Appointment  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private ZonedDateTime dateTime;
    private boolean booked = false;
    private String clientName;

    private String email;
    private String phone;


    private ServiceType serviceType;
}
