package com.example.Specialist.service;

import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.entity.Program;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ProgramMapper;
import com.example.Specialist.repository.ProgramRepository;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ProgramService {

    private final ProgramRepository programRepository;
    private  final ProgramMapper programMapper;
    private final FileUploadService fileUploadService;

    @Transactional(readOnly = true)
    public ResponseEntity<?> getAll() {

       // List<ProgramDto> programDtoList = programMapper.toDto(programRepository.findAll());
        List<Program> programs = programRepository.findAll();
        List<ProgramDto> programDtoList = programs.stream()
                .map(program -> {
                    ProgramDto dto = programMapper.toDto(program);
                    if (program.getPicture() != null) {
                        dto.setPicture(fileUploadService.generatePresignedGetUrl(program.getPicture(), Duration.ofHours(1)));
                    }
                    if (program.getVideoUrl() != null) {
                        dto.setVideoUrl(fileUploadService.generatePresignedGetUrl(program.getVideoUrl(), Duration.ofHours(1)));
                    }
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(programDtoList);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> getById(Long id) {
        Program program = programRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        ProgramDto programDto = programMapper.toDto(program);
        if (program.getPicture() != null) {
            programDto.setPicture(fileUploadService.generatePresignedGetUrl(program.getPicture(), Duration.ofHours(1)));
        }
        if (program.getVideoUrl() != null) {
            programDto.setVideoUrl(fileUploadService.generatePresignedGetUrl(program.getVideoUrl(), Duration.ofHours(1)));
        }
        return ResponseEntity.ok(programDto);
    }

    @Transactional
    public ResponseEntity<?> save(ProgramDto dto) {

        Program program = programMapper.toEntity(dto);
        programRepository.save(program);
        ProgramDto programDto = programMapper.toDto(program);
        return ResponseEntity.created(URI.create("/program/" + program.getId())).body(programDto);
    }

    @Transactional
    public ResponseEntity<?> update(ProgramDto programDto, Long id) {
        Program program = programRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));


        if (programDto.getPicture() != null && !programDto.getPicture().equals(program.getPicture())) {
            if (program.getPicture() != null) {
                fileUploadService.deleteFile(program.getPicture());
            }
            program.setPicture(programDto.getPicture());
        }
        programMapper.updateEntityFromDto(programDto, program);
        programRepository.save(program);
        return ResponseEntity.ok().build();
    }

    @Transactional
    public ResponseEntity<?> delete(Long id) {
        Program program = programRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        try {
            if (program.getPicture() != null) {
                fileUploadService.deleteFile(program.getPicture());
            }
            if (program.getVideoUrl() != null) {
                fileUploadService.deleteFile(program.getVideoUrl());
            }
            programRepository.delete(program);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }



}
