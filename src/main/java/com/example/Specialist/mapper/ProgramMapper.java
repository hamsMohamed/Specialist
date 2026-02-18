package com.example.Specialist.mapper;

import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.dto.ProgramFormatDto;
import com.example.Specialist.dto.ProgramStageDto;
import com.example.Specialist.entity.Program;
import com.example.Specialist.entity.ProgramFormat;
import com.example.Specialist.entity.ProgramStage;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import org.mapstruct.*;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Mapper(componentModel = "spring",
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProgramMapper {


    @Mapping(target = "videoUrl", source = "videoUrl")
    @Mapping(target = "picture", source = "picture")
    ProgramDto toDto(Program program);

    List<ProgramDto> toDto(List<Program> programList);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "videoUrl", source = "videoUrl")
    @Mapping(target = "picture", source = "picture")
    @Mapping(target = "stages", source = "stages", qualifiedByName = "mapStages")
    @Mapping(target = "formats", source = "formats", qualifiedByName = "mapFormats")
    Program toEntity(ProgramDto programDto);

    List<Program> toEntity(List<ProgramDto> programDtoList);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "videoUrl", source = "videoUrl")
    @Mapping(target = "picture", source = "picture")
    @Mapping(target = "stages", source = "stages", qualifiedByName = "mapStages")
    @Mapping(target = "formats", source = "formats", qualifiedByName = "mapFormats")
    Program updateEntityFromDto(ProgramDto programDto, @MappingTarget Program program);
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
                        .build())
                .collect(Collectors.toList());
    }

    @Named("mapFormats")
    default List<ProgramFormat> mapFormats(List<ProgramFormatDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        return dtos.stream()
                .map(dto -> ProgramFormat.builder()
                        .name(dto.getName())
                        .description(dto.getDescription())
                        .build())
                .collect(Collectors.toList());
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

