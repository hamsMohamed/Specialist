package com.example.Specialist.controller;

import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.dto.SubscriptionDto;
import com.example.Specialist.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/subscription")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;


    @GetMapping
    public ResponseEntity<?> getAll()
    {
        return subscriptionService.getAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return subscriptionService.getById(id);
    }
    @PostMapping
    public ResponseEntity<?>save( @RequestBody SubscriptionDto subscriptionDto)
    {
        return subscriptionService.save(subscriptionDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?>delete(@PathVariable Long id)
    {
        return subscriptionService.delete(id);
    }
}
