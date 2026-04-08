package com.example.Specialist.service;

import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.entity.HookQuestion;
import com.example.Specialist.entity.Program;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ProgramMapper;
import com.example.Specialist.repository.ProgramRepository;
import com.example.Specialist.service.common.CloudinaryService;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class ProgramService {

    private final ProgramRepository programRepository;
    private final ProgramMapper programMapper;
    private final CloudinaryService cloudinaryService;
    // ====================== GET ALL ======================
    @Transactional(readOnly = true)
    public ResponseEntity<List<ProgramDto>> getAll() {
        List<Program> programs = programRepository.findAll();
        List<ProgramDto> dtos = programs.stream()
                .map(programMapper::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    // ====================== GET BY ID ======================
    @Transactional(readOnly = true)
    public ResponseEntity<ProgramDto> getById(Long id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", id));

        return ResponseEntity.ok(programMapper.toDto(program));
    }

    // ====================== GET BY NAME ======================
    @Transactional(readOnly = true)
    public ResponseEntity<ProgramDto> getByName(String name) {
        Program program = programRepository.findByServiceName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "name", name));

        return ResponseEntity.ok(programMapper.toDto(program));
    }

    // ====================== GET ALL WITH HOOK QUESTIONS ======================
    @Transactional(readOnly = true)
    public ResponseEntity<List<ProgramDto>> getAllWithHookQuestions() {
        List<Program> programs = programRepository.findAllProgramsWithHookQuestions();
        List<ProgramDto> dtos = programs.stream()
                .map(programMapper::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    // ====================== GET ALL PROGRAM NAMES ======================
    public List<String> getAllProgramNames() {
        return programRepository.findAllProgramNames();
    }

    // ====================== GET HOOK QUESTIONS BY PROGRAM NAME ======================
    @Transactional(readOnly = true)
    public ResponseEntity<List<HookQuestion>> getHookQuestionsByProgramName(String programName) {
        List<HookQuestion> hookQuestions = programRepository.findHookQuestionsByProgramName(programName);

        if (hookQuestions.isEmpty()) {
            throw new ResourceNotFoundException("HookQuestion", "programName", programName);
        }

        return ResponseEntity.ok(hookQuestions);
    }

    // ====================== SAVE ======================
    @Transactional
    public ResponseEntity<ProgramDto> save(ProgramDto dto) {
        Program program = programMapper.toEntity(dto);
        Program saved = programRepository.save(program);

        return ResponseEntity.created(URI.create("/api/programs/" + saved.getId()))
                .body(programMapper.toDto(saved));
    }

    // ====================== UPDATE ======================
    @Transactional
    public ResponseEntity<ProgramDto> update(ProgramDto dto, Long id) {
        Program existing = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", id));

        // حذف الملفات القديمة لو اتغيرت
        deleteOldFilesIfChanged(existing, dto);

        mergeCollections(existing, dto);

        // تحديث الـ entity باستخدام Mapper (void)
        programMapper.updateEntityFromDto(dto, existing);

        // الآن نعمل merge يدوي للـ Collections (ده الحل الآمن)


        Program saved = programRepository.save(existing);

        return ResponseEntity.ok(programMapper.toDto(saved));
    }

    // ====================== DELETE ======================
    @Transactional
    public ResponseEntity<Void> delete(Long id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", id));

        deleteAllRelatedFiles(program);
        programRepository.delete(program);

        return ResponseEntity.noContent().build();
    }

    // ====================== Helper Methods (Cloudinary) ======================

    /**
     * حذف الملفات القديمة عند الـ Update لو اتغيرت
     */
    private void deleteOldFilesIfChanged(Program existing, ProgramDto dto) {
        // Background Picture
        if (dto.getBackgroundPicture() != null &&
                !dto.getBackgroundPicture().equals(existing.getBackgroundPicture())) {
            deleteFileIfExists(existing.getBackgroundPicture());
        }

        // Video URL
        if (dto.getVideoUrl() != null &&
                !dto.getVideoUrl().equals(existing.getVideoUrl())) {
            deleteFileIfExists(existing.getVideoUrl());
        }

        // Icons in related collections
        deleteIconsFromCollection(existing.getHookQuestionList());
        deleteIconsFromCollection(existing.getProgramAdvantageList());
        deleteIconsFromCollection(existing.getStages());
        deleteIconsFromCollection(existing.getFormats());
    }

    /**
     * حذف كل الملفات المرتبطة بالـ Program عند الحذف
     */
    private void deleteAllRelatedFiles(Program program) {
        deleteFileIfExists(program.getBackgroundPicture());
        deleteFileIfExists(program.getVideoUrl());

        deleteIconsFromCollection(program.getHookQuestionList());
        deleteIconsFromCollection(program.getProgramAdvantageList());
        deleteIconsFromCollection(program.getStages());
        deleteIconsFromCollection(program.getFormats());
    }

    /**
     * حذف ملف واحد من Cloudinary
     */
    private void deleteFileIfExists(String url) {
        if (url != null && !url.isBlank()) {
            try {
                cloudinaryService.deleteFileByUrl(url);
            } catch (Exception e) {
                // لا نوقف العملية لو فشل حذف ملف
                log.warn("Failed to delete file from Cloudinary: {}", url, e);
            }
        }
    }

    /**
     * حذف أيقونات من أي Collection
     */
    private void deleteIconsFromCollection(List<?> collection) {
        if (collection == null || collection.isEmpty()) return;

        for (Object item : collection) {
            String iconUrl = extractIconUrl(item);
            deleteFileIfExists(iconUrl);
        }
    }

    /**
     * استخراج رابط الأيقونة باستخدام Reflection (مرن)
     */
    private String extractIconUrl(Object obj) {
        if (obj == null) return null;
        try {
            Method getIconMethod = obj.getClass().getMethod("getIcon");
            return (String) getIconMethod.invoke(obj);
        } catch (Exception e) {
            return null;
        }
    }
    private void mergeCollections(Program existing, ProgramDto dto) {

        // Formats
        if (dto.getFormats() != null) {
            existing.setFormats(programMapper.mapFormats(dto.getFormats()));
        }

        // Stages
        if (dto.getStages() != null) {
            existing.setStages(programMapper.mapStages(dto.getStages()));
        }

        // Hook Questions
        if (dto.getHookQuestionList() != null) {
            existing.setHookQuestionList(programMapper.mapQuestions(dto.getHookQuestionList()));
        }

        // Program Advantages
        if (dto.getProgramAdvantageList() != null) {
            existing.setProgramAdvantageList(programMapper.mapAdvantage(dto.getProgramAdvantageList()));
        }
    }
}




