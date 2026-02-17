package com.example.Specialist.service;
import com.example.Specialist.dto.ContactUsDto;
import com.example.Specialist.entity.ContactUs;
import com.example.Specialist.entity.Services;
import com.example.Specialist.exception.ErrorCodes;
import com.example.Specialist.exception.ResourceNotFoundException;
import com.example.Specialist.exception.ResourceRelatedException;
import com.example.Specialist.mapper.ContactUsMapper;
import com.example.Specialist.repository.ContactUsRepository;
import com.example.Specialist.repository.ServicesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ContactUsService {

    private final ContactUsRepository contactUsRepository;

    private final  ServicesRepository servicesRepository;

    private final ContactUsMapper contactUsMapper;

    public ResponseEntity<?> getAll() {

        List<ContactUsDto> subscriptionDtoList = contactUsMapper.toDto(contactUsRepository.findAllContacts());
        return ResponseEntity.ok(subscriptionDtoList);
    }
    public ResponseEntity<?> getAllContactByServiceId(Long serviceId) {

        Services services = servicesRepository.findById(serviceId).
                orElseThrow(() -> new ResourceNotFoundException(Services.class.getSimpleName(), serviceId));

        List<ContactUsDto> subscriptionDtoList = contactUsMapper.toDto(contactUsRepository.findByServiceId(serviceId));
        return ResponseEntity.ok(subscriptionDtoList);
    }

    public ResponseEntity<?> getById(Long id) {
        ContactUs contactUs = contactUsRepository.findByContactId(id).
                orElseThrow(() -> new ResourceNotFoundException(ContactUs.class.getSimpleName(), id));
        ContactUsDto contactUsDto = contactUsMapper.toDto(contactUs);
        return ResponseEntity.ok(contactUsDto);
    }

    public ResponseEntity<?> save(ContactUsDto dto) {

        ContactUs contactUs = contactUsMapper.toEntity(dto);
        contactUs.setCreatedDate(LocalDateTime.now());
        contactUsRepository.save(contactUs);
        ContactUsDto contactUsDto = contactUsMapper.toDto(contactUs);
        return ResponseEntity.created(URI.create("/contact-us/" + contactUs.getId())).body(contactUsDto);
    }


    public ResponseEntity<?> delete(Long id) {
        ContactUs subscription = contactUsRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(ContactUs.class.getSimpleName(), id));
        try {
            contactUsRepository.delete(subscription);
        } catch (Exception exception) {
            throw new ResourceRelatedException(Services.class.getSimpleName(), "id", id.toString(), ErrorCodes.RELATED_RESOURCE);
        }
        return ResponseEntity.noContent().build();
    }

}
