package com.example.Specialist.controller;

import com.example.Specialist.dto.ClientReviewDto;
import com.example.Specialist.service.ClientReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/client-review")
public class ClientReviewController {
    private final ClientReviewService clientReviewService;

    @GetMapping
    public ResponseEntity<?> getAll()
    {
        return clientReviewService.getAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return clientReviewService.getById(id);
    }
    @PostMapping
    public ResponseEntity<?>save(@RequestBody ClientReviewDto clientReviewDto)
    {
        return clientReviewService.save(clientReviewDto);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?>update(@RequestBody ClientReviewDto clientReviewDto,
                                   @PathVariable Long id)
    {
        return clientReviewService.update(clientReviewDto, id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?>delete(@PathVariable Long id)
    {
        return clientReviewService.delete(id);
    }
}
