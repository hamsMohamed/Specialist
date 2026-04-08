package com.example.Specialist.mapper;

import com.example.Specialist.dto.*;
import com.example.Specialist.entity.*;

import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import org.mapstruct.*;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Mapper(componentModel = "spring",
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProgramMapper {


    @Mapping(target = "videoUrl", source = "videoUrl")
    @Mapping(target = "backgroundPicture", source = "backgroundPicture")
    ProgramDto toDto(Program program);

    List<ProgramDto> toDto(List<Program> programList);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "videoUrl", source = "videoUrl")
    @Mapping(target = "backgroundPicture", source = "backgroundPicture")
    @Mapping(target = "stages", source = "stages", qualifiedByName = "mapStages")
    @Mapping(target = "formats", source = "formats", qualifiedByName = "mapFormats")
    @Mapping(target = "programAdvantageList", source = "programAdvantageList", qualifiedByName = "mapAdvantage")
    @Mapping(target = "hookQuestionList", source = "hookQuestionList", qualifiedByName = "mapQuestions")
    Program toEntity(ProgramDto programDto);

    List<Program> toEntity(List<ProgramDto> programDtoList);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "formats", ignore = true)
    @Mapping(target = "stages", ignore = true)
    @Mapping(target = "hookQuestionList", ignore = true)
    @Mapping(target = "programAdvantageList", ignore = true)
    @Mapping(target = "backgroundPicture", ignore = true)   // لأنك بتتعامل معاه يدوي
    @Mapping(target = "videoUrl", ignore = true)
    void updateEntityFromDto(ProgramDto programDto, @MappingTarget Program program);
    @Named("mapStages")
    default List<ProgramStage> mapStages(List<ProgramStageDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        return dtos.stream()
                .map(dto -> ProgramStage.builder()
                        .name(dto.getName())
                        .orderIndex(dto.getOrderIndex())
                        .description(dto.getDescription())
                        .icon(dto.getIcon())
                        .build())
                .collect(Collectors.toList());
    }


    @Named("mapAdvantage")
    default List<ProgramAdvantage> mapAdvantage(List<ProgramAdvantageDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        return dtos.stream()
                .map(dto -> ProgramAdvantage.builder()
                        .name(dto.getName())
                        .description(dto.getDescription())
                        .icon(dto.getIcon())
                        .build())
                .collect(Collectors.toList());
    }
    @Named("mapQuestions")
    default List<HookQuestion> mapQuestions(List<HookQuestionDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        return dtos.stream()
                .map(dto -> HookQuestion.builder()
                        .question(dto.getQuestion())
                        .answer(dto.getAnswer())
                        .icon(dto.getIcon())
                        .build())
                .collect(Collectors.toList());
    }

    // ====================== Mapping for ProgramFormat ======================



    @Named("mapFormats")
    default List<ProgramFormat> mapFormats(List<ProgramFormatDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        return dtos.stream()
                .map(this::mapFormatDtoToEntity)
                .collect(Collectors.toList());
    }

    @Named("mapFormatDtoToEntity")
    default ProgramFormat mapFormatDtoToEntity(ProgramFormatDto dto) {
        if (dto == null) {
            return ProgramFormat.builder()
                    .descriptionList(new ArrayList<>())
                    .build();
        }

        return ProgramFormat.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .descriptionList(dto.getDescriptionList() != null
                        ? new ArrayList<>(dto.getDescriptionList())
                        : new ArrayList<>())
                .build();
    }

    @Named("mapFormatsToDto")
    default List<ProgramFormatDto> mapFormatsToDto(List<ProgramFormat> formats) {
        if (formats == null || formats.isEmpty()) {
            return new ArrayList<>();
        }

        return formats.stream()
                .map(this::mapFormatToDto)
                .collect(Collectors.toList());
    }

    @Named("mapFormatToDto")
    default ProgramFormatDto mapFormatToDto(ProgramFormat format) {
        if (format == null) {
            return new ProgramFormatDto();
        }

        return ProgramFormatDto.builder()
                .name(format.getName())
                .icon(format.getIcon())
                .descriptionList(format.getDescriptionList() != null
                        ? new ArrayList<>(format.getDescriptionList())
                        : new ArrayList<>())
                .build();
    }

    @AfterMapping
    default void mergeCollections(@MappingTarget Program entity, ProgramDto dto) {

        // Hook Questions
        if (dto.getHookQuestionList() != null) {
            entity.setHookQuestionList(mapQuestions(dto.getHookQuestionList()));
        }

        // Formats
        if (dto.getFormats() != null) {
            entity.setFormats(mapFormats(dto.getFormats()));
        }

        // Stages
        if (dto.getStages() != null) {
            entity.setStages(mapStages(dto.getStages()));
        }

        // Program Advantage
        if (dto.getProgramAdvantageList() != null) {
            entity.setProgramAdvantageList(mapAdvantage(dto.getProgramAdvantageList()));
        }
    }

    // لو عايزة تضيفي @AfterMapping للتحكم الإضافي (اختياري)
    @AfterMapping
    default void afterToEntity(@MappingTarget Program entity, ProgramDto dto) {
        // مثال: لو عايزة تضيفي validation أو default values
        if (entity.getStages() != null) {
            // ممكن ترتبي الـ orderIndex هنا لو الـ frontend مش مرتبهم
            IntStream.range(0, entity.getStages().size())
                    .forEach(i -> entity.getStages().get(i).setOrderIndex(i + 1));
        }
    }
}

