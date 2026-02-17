package com.example.Specialist.mapper;

import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.dto.SubscriptionDto;
import com.example.Specialist.entity.Services;
import com.example.Specialist.entity.Subscription;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SubscriptionMapper {

    SubscriptionDto toDto(Subscription subscription);

    List<SubscriptionDto> toDto(List<Subscription> subscriptionList);

    Subscription toEntity(SubscriptionDto subscriptionDto);

    List<Subscription> toEntity(List<SubscriptionDto> subscriptionDtoList);

    Subscription updateEntityFromDto(SubscriptionDto subscriptionDto, @MappingTarget Subscription subscription);
}
