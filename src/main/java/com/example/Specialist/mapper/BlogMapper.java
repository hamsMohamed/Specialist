package com.example.Specialist.mapper;

import com.example.Specialist.dto.BlogDto;
import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.entity.Blog;
import com.example.Specialist.entity.Program;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BlogMapper {

    @Mapping(target = "picture", source = "picture")
    BlogDto toDto(Blog blog);

    List<BlogDto> toDto(List<Blog> blogList);

    @Mapping(target = "picture", source = "picture")
    Blog toEntity(BlogDto blogDto);

    List<Blog> toEntity(List<BlogDto> blogDtoList);

    @Mapping(target = "picture", source = "picture")
    Program updateEntityFromDto(BlogDto blogDto, @MappingTarget Blog blog);
}
