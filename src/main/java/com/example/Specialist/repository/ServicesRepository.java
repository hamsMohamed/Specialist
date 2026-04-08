package com.example.Specialist.repository;

import com.example.Specialist.entity.Services;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

public interface ServicesRepository extends JpaRepository<Services,Long> {

    @Query(value = "select s from Services s where s.name= :name ")
    Optional<Services> findByServiceName(@Param("name") String name);

    @Query("SELECT s.name FROM Services s")
    List<String> findAllServiceNames();
}
