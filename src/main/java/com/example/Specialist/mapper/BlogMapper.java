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


    BlogDto toDto(Blog blog);

    List<BlogDto> toDto(List<Blog> blogList);


    Blog toEntity(BlogDto blogDto);

    List<Blog> toEntity(List<BlogDto> blogDtoList);

    @Mapping(target = "picture", ignore = true)
    @Mapping(target = "id", ignore = true)
    Blog updateEntityFromDto(BlogDto blogDto, @MappingTarget Blog blog);
}
