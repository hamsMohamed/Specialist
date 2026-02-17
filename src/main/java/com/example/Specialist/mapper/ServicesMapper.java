package com.example.Specialist.mapper;

import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.entity.Services;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServicesMapper {


    ServicesDto toDto(Services services);

    List<ServicesDto> toDto(List<Services> servicesList);

     Services toEntity(ServicesDto servicesDto);

     List<Services> toEntity(List<ServicesDto> servicesDtoList);

     Services updateEntityFromDto(ServicesDto servicesDto, @MappingTarget Services services);


}
