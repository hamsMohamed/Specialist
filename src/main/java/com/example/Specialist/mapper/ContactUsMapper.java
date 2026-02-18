package com.example.Specialist.mapper;
import com.example.Specialist.dto.ContactUsDto;
import com.example.Specialist.entity.ContactUs;
import com.example.Specialist.repository.ServicesRepository;
import com.example.Specialist.utils.HibernateUtils;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.List;

@Mapper(componentModel = "spring",
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
        )
public abstract class ContactUsMapper {

    @Autowired
    private ServicesRepository servicesRepository;
    @Autowired
    private ServicesMapper servicesMapper;


    @Mappings(value = {
            @Mapping(source = "services", target = "services", ignore = true)
    })
   public abstract ContactUsDto toDto(ContactUs contactUs);
   public abstract   List<ContactUsDto> toDto(List<ContactUs> contactUsList);

    @AfterMapping
    public void toDtoAfterMapping(ContactUs entity, @MappingTarget ContactUsDto dto) {

        if (HibernateUtils.isConvertible(entity.getServices())) {
            dto.setServices(servicesMapper.toDto(entity.getServices()));
        }
    }

    @InheritInverseConfiguration
    public abstract   ContactUs toEntity(ContactUsDto contactUsDto);
    public abstract List<ContactUs> toEntity(List<ContactUsDto> contactUsDtoList);

    @AfterMapping
    public void toEntityAfterMapping(ContactUsDto dto, @MappingTarget ContactUs  entity) {
        if (dto.getServices() != null) {
            entity.setServices(servicesRepository.findById(dto.getServices().getId()).get());
        }
    }


    @InheritInverseConfiguration
    @Mapping(target = "id", ignore = true)
    public abstract ContactUs updateEntityFromDto(ContactUsDto contactUsDto, @MappingTarget ContactUs contactUs);
}
