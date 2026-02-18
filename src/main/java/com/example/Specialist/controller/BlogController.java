package com.example.Specialist.controller;

import com.example.Specialist.dto.BlogDto;
import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/blog")
public class BlogController {

   private final BlogService blogService;

    @GetMapping
    public ResponseEntity<?> getAll()
    {
        return blogService.getAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return blogService.getById(id);
    }
    @PostMapping
    public ResponseEntity<?>save(@RequestBody BlogDto blogDto)
    {
        return blogService.save(blogDto);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?>update(@RequestBody BlogDto blogDto,
                                   @PathVariable Long id)
    {
        return blogService.update(blogDto, id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?>delete(@PathVariable Long id)
    {
        return blogService.delete(id);
    }
}
