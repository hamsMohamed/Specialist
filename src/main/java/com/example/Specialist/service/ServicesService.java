package com.example.Specialist.service;

import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceAlreadyExistsException;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ServicesMapper;
import com.example.Specialist.repository.ServicesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServicesService {

    private final ServicesRepository servicesRepository;

    private final ServicesMapper servicesMapper;

    public ResponseEntity<?> getAll() {

        List<ServicesDto> servicesDtoList = servicesMapper.toDto(servicesRepository.findAll());
        return ResponseEntity.ok(servicesDtoList);
    }

    public ResponseEntity<?> getById(Long id) {
        Services services = servicesRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        ServicesDto servicesDto = servicesMapper.toDto(services);
        return ResponseEntity.ok(servicesDto);
    }

    public ResponseEntity<?> save(ServicesDto dto) {
        Optional<Services> existArabicName = servicesRepository.findByServiceName(dto.getName());
        if (existArabicName.isPresent()) {
            throw new ResourceAlreadyExistsException(Services.class.getSimpleName(), "Service Name", dto.getName(), ErrorCodes.DUPLICATE_SERVICE_NAME);

        }
        Services services = servicesMapper.toEntity(dto);
        servicesRepository.save(services);
        ServicesDto servicesDto = servicesMapper.toDto(services);
        return ResponseEntity.created(URI.create("/services/" + services.getId())).body(servicesDto);
    }


    public ResponseEntity<?> update(ServicesDto servicesDto, Long id) {
        Services services = servicesRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        Optional<Services> existArabicName = servicesRepository.findByServiceName(servicesDto.getName());
        if (existArabicName.isPresent() && !existArabicName.get().getId().equals(id)) {
            throw new ResourceAlreadyExistsException(Services.class.getSimpleName(), "Service Name", servicesDto.getName(), ErrorCodes.DUPLICATE_SERVICE_NAME);
        }
        servicesMapper.updateEntityFromDto(servicesDto, services);
        servicesRepository.save(services);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<?> delete(Long id) {
        Services services = servicesRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        try {
            servicesRepository.delete(services);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }


}
