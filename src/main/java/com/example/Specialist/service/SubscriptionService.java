package com.example.Specialist.service;

import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.dto.SubscriptionDto;
import com.example.Specialist.entity.Services;
import com.example.Specialist.entity.Subscription;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceAlreadyExistsException;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ServicesMapper;
import com.example.Specialist.mapper.SubscriptionMapper;
import com.example.Specialist.repository.ServicesRepository;
import com.example.Specialist.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    private final SubscriptionMapper subscriptionMapper;

    public ResponseEntity<?> getAll() {

        List<SubscriptionDto> subscriptionDtoList = subscriptionMapper.toDto(subscriptionRepository.findAll());
        return ResponseEntity.ok(subscriptionDtoList);
    }

    public ResponseEntity<?> getById(Long id) {
        Subscription subscription = subscriptionRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        SubscriptionDto subscriptionDto = subscriptionMapper.toDto(subscription);
        return ResponseEntity.ok(subscriptionDto);
    }

    public ResponseEntity<?> save(SubscriptionDto dto) {
        Optional<Subscription> existArabicName = subscriptionRepository.findBySubscriptionEmail(dto.getEmail());
        if (existArabicName.isPresent()) {
            throw new ResourceAlreadyExistsException(Services.class.getSimpleName(), "The Email", dto.getEmail(), ErrorCodes.DUPLICATE_SUBSCRIPTION_EMAIL);
        }
        Subscription subscription = subscriptionMapper.toEntity(dto);
        subscription.setCreatedDate(LocalDateTime.now());
        subscriptionRepository.save(subscription);
        SubscriptionDto servicesDto = subscriptionMapper.toDto(subscription);
        return ResponseEntity.created(URI.create("/subscription/" + subscription.getId())).body(servicesDto);
    }




    public ResponseEntity<?> delete(Long id) {
        Subscription subscription = subscriptionRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Subscription.class.getSimpleName(), id));
        try {
            subscriptionRepository.delete(subscription);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }
}
