package com.example.Specialist.controller;
import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.service.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    @GetMapping("/names")
    public ResponseEntity<List<String>> getAllServiceNames() {
        List<String> names = servicesService.getAllServiceNames();
        return ResponseEntity.ok(names);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return servicesService.getById(id);
    }
    @GetMapping("/name/{name}")
    public ResponseEntity<?> getById(@PathVariable String name)
    {
        return servicesService.findByServiceName(name);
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

//    @PostMapping(consumes = "multipart/form-data")
//    public ResponseEntity<?> save(
//            @RequestParam("name") String name,
//            @RequestParam("description") String description,
//            @RequestParam("price") int price,
//            @RequestParam(value = "backgroundPicture", required = false) MultipartFile backgroundPicture,
//            @RequestParam(value = "icon", required = false) MultipartFile icon
//    ) {
//        ServicesDto servicesDto = ServicesDto.builder().description(description)
//                .price(price)
//                .name(name)
//                .build();
//        return servicesService.save(servicesDto, backgroundPicture, icon);
//    }


}
