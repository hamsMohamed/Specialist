package com.example.Specialist.controller;

import com.example.Specialist.dto.ContactUsDto;
import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.service.ContactUsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/contact-us")
public class ContactUsController {

    private final ContactUsService contactUsService;

    @GetMapping
    public ResponseEntity<?> getAll()
    {
        return contactUsService.getAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return contactUsService.getById(id);
    }
    @GetMapping("/service/{serviceId}")
    public ResponseEntity<?>getAllByServiceId(@PathVariable Long serviceId)
    {
        return contactUsService.getAllContactByServiceId(serviceId);
    }
    @PostMapping
    public ResponseEntity<?>save(@RequestBody ContactUsDto contactUsDto)
    {
        return contactUsService.save(contactUsDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?>delete(@PathVariable Long id)
    {
        return contactUsService.delete(id);
    }


}
