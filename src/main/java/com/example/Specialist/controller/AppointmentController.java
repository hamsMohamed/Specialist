package com.example.Specialist.controller;

import com.example.Specialist.dto.AppointmentDto;
import com.example.Specialist.service.AppointmentService;

import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;


@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping("/available")
    public List<ZonedDateTime> getAvailable(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(defaultValue = "31")  int daysAhead) {

        return appointmentService.getAvailableSlots(fromDate, daysAhead);
    }

    @PostMapping("/book")
    public ResponseEntity<?> book(@Valid @RequestBody AppointmentDto request) {

        return  appointmentService.bookSlot(request);

    }
}
