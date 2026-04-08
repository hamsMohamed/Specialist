package com.example.Specialist.mapper;

import com.example.Specialist.dto.BlogDto;
import com.example.Specialist.dto.ClientReviewDto;
import com.example.Specialist.entity.Blog;
import com.example.Specialist.entity.ClientReview;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClientReviewMapper {

    @Mapping(target = "video", source = "video")
    ClientReviewDto toDto(ClientReview clientReview);

    List<ClientReviewDto> toDto(List<ClientReview> clientReviewList);

    @Mapping(target = "video", source = "video")
    ClientReview toEntity(ClientReviewDto clientReviewDto);

    List<ClientReview> toEntity(List<ClientReviewDto> clientReviewDtoList);

    @Mapping(target = "video", source = "video")
    ClientReview updateEntityFromDto(ClientReviewDto clientReviewDto, @MappingTarget ClientReview clientReview);
}
