package com.example.Specialist.repository;

import com.example.Specialist.entity.ContactUs;

import com.example.Specialist.entity.Services;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContactUsRepository extends JpaRepository<ContactUs,Long> {


    @Query(value = "SELECT c FROM ContactUs  c LEFT JOIN FETCH c.services ORDER BY c.createdDate DESC")
    List<ContactUs>findAllContacts();

    @Query(value = "SELECT c FROM ContactUs  c LEFT JOIN FETCH c.services WHERE c.services.id= :serviceId")
    List<ContactUs> findByServiceId(@Param("serviceId")Long serviceId);

    @Query(value = "SELECT c FROM ContactUs  c LEFT JOIN FETCH c.services WHERE c.id= :id")
   Optional<ContactUs>findByContactId(@Param("id")Long id);

}
