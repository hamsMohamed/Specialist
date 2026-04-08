package com.example.Specialist.service;

import com.example.Specialist.dto.ProgramDto;
import com.example.Specialist.dto.ServicesDto;
import com.example.Specialist.entity.Program;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceAlreadyExistsException;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ServicesMapper;
import com.example.Specialist.repository.ServicesRepository;
import com.example.Specialist.service.common.CloudinaryService;
import com.example.Specialist.service.common.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServicesService {


    private final CloudinaryService cloudinaryService;


    private final ServicesRepository servicesRepository;


    private final ServicesMapper servicesMapper;

    public ResponseEntity<?> getAll() {

       // List<ServicesDto> servicesDtoList = servicesMapper.toDto(servicesRepository.findAll());
        List<Services> services = servicesRepository.findAll();
        List<ServicesDto> servicesDtoList = services.stream()
                .map(services1 -> {
                    ServicesDto dto = servicesMapper.toDto(services1);

                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(servicesDtoList);
    }
    public List<String> getAllServiceNames() {
        return servicesRepository.findAllServiceNames();
    }

    public ResponseEntity<?> getById(Long id) {
        Services services = servicesRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        ServicesDto servicesDto = servicesMapper.toDto(services);

        return ResponseEntity.ok(servicesDto);
    }
    public ResponseEntity<?> findByServiceName(String name) {
        Optional<Services> existArabicName = servicesRepository.findByServiceName(name);
        ServicesDto servicesDto = servicesMapper.toDto(existArabicName.get());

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


//    public ResponseEntity<?> save(ServicesDto dto,
//                                  MultipartFile backgroundPicture,
//                                  MultipartFile icon) {
//        // 1. التحقق من وجود اسم مكرر
//        Optional<Services> existArabicName = servicesRepository.findByServiceName(dto.getName());
//        if (existArabicName.isPresent()) {
//            throw new ResourceAlreadyExistsException(
//                    Services.class.getSimpleName(),
//                    "Service Name",
//                    dto.getName(),
//                    ErrorCodes.DUPLICATE_SERVICE_NAME
//            );
//        }
//
//        try {
//            // 2. رفع الصور على Cloudinary
//            if (backgroundPicture != null && !backgroundPicture.isEmpty()) {
//                String backgroundUrl = cloudinaryService.uploadFile(
//                        backgroundPicture,"services/img"
//
//                );
//                dto.setBackgroundPictureUrl(backgroundUrl);
//            }
//
//            if (icon != null && !icon.isEmpty()) {
//                String iconUrl = cloudinaryService.uploadFile(
//                        icon,"services/icon"
//                );
//                dto.setIconUrl(iconUrl);
//            }
//
//            // 3. حفظ في Database
//            Services services = servicesMapper.toEntity(dto);
//            servicesRepository.save(services);
//
//            ServicesDto servicesDto = servicesMapper.toDto(services);
//            return ResponseEntity.created(URI.create("/services/" + services.getId()))
//                    .body(servicesDto);
//
//        } catch (IOException e) {
//            return ResponseEntity.badRequest()
//                    .body("Failed to upload images: " + e.getMessage());
//        }
//    }



    public ResponseEntity<?> update(ServicesDto servicesDto, Long id) {
        Services services = servicesRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        Optional<Services> existArabicName = servicesRepository.findByServiceName(servicesDto.getName());
        if (existArabicName.isPresent() && !existArabicName.get().getId().equals(id)) {
            throw new ResourceAlreadyExistsException(Services.class.getSimpleName(), "Service Name", servicesDto.getName(), ErrorCodes.DUPLICATE_SERVICE_NAME);
        }
        if (servicesDto.getBackgroundPicture() != null && !servicesDto.getBackgroundPicture().equals(services.getBackgroundPicture())) {
            if (services.getBackgroundPicture() != null) {
                cloudinaryService.deleteFileByUrl(services.getBackgroundPicture());
            }
            services.setBackgroundPicture(servicesDto.getBackgroundPicture());
        }
        if (servicesDto.getIcon() != null && !servicesDto.getIcon().equals(services.getIcon())) {
            if (services.getIcon() != null) {
                cloudinaryService.deleteFileByUrl(services.getIcon());
            }
            services.setIcon(servicesDto.getIcon());
        }
        servicesMapper.updateEntityFromDto(servicesDto, services);
        Services saved =   servicesRepository.save(services);
        ServicesDto responseDto = servicesMapper.toDto(saved);


        return ResponseEntity.ok().build();
    }

    public ResponseEntity<?> delete(Long id) {
        Services services = servicesRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), id));
        try {
            if (services.getBackgroundPicture() != null) {
                cloudinaryService.deleteFileByUrl(services.getBackgroundPicture());
            }
            if (services.getIcon() != null) {
                cloudinaryService.deleteFileByUrl(services.getIcon());
            }
            servicesRepository.delete(services);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }


}
