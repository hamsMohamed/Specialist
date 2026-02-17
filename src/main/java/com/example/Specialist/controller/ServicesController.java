package com.example.Specialist.controller;

import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.service.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/services")
public class ServicesController {


    private final ServicesService servicesService;


    @GetMapping
    public ResponseEntity<?> getAll()
    {
        return servicesService.getAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return servicesService.getById(id);
    }
    @PostMapping
    public ResponseEntity<?>save(@RequestBody ServicesDto servicesDto)
    {
        return servicesService.save(servicesDto);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?>update(@RequestBody ServicesDto servicesDto,
                                   @PathVariable Long id)
    {
        return servicesService.update(servicesDto, id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?>delete(@PathVariable Long id)
    {
        return servicesService.delete(id);
    }

}
