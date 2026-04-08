package com.example.Specialist.controller;

import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.entity.HookQuestion;
import com.example.Specialist.service.ProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.core.Response;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/program")
public class ProgramController {

    private final ProgramService programService;
    @GetMapping
    public ResponseEntity<?>getAll()
    {
        return programService.getAll();
    }
    @GetMapping("/names")
    public ResponseEntity<List<String>> getAllProgramNames() {
        List<String> names = programService.getAllProgramNames();
        return ResponseEntity.ok(names);
    }
    @GetMapping("/all/hook")
    public ResponseEntity<List<ProgramDto>> getAllWithHookQuestions() {
        return programService.getAllWithHookQuestions();
    }
    @GetMapping("/names/name/{programName}")
    public ResponseEntity<ProgramDto> getByProgramName(@PathVariable String programName) {
        return programService.getByName(programName);
    }
    @GetMapping("/hook/{programName}")
    public ResponseEntity<List<HookQuestion>> getHookQuestionsByProgramName(@PathVariable String programName) {
        return programService.getHookQuestionsByProgramName(programName);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id)
    {
        return programService.getById(id);
    }
    @PostMapping
    public ResponseEntity<?>save(@RequestBody ProgramDto programDto)
    {
        return programService.save(programDto);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?>update(@RequestBody ProgramDto programDto,
                                   @PathVariable Long id)
    {
        return programService.update(programDto, id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?>delete(@PathVariable Long id)
    {
        return programService.delete(id);
    }
}
