package com.example.Specialist.repository;

import com.example.Specialist.entity.Services;
import com.example.Specialist.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {

    @Query(value = "select s from Subscription s where s.email= :email")
    Optional<Subscription> findBySubscriptionEmail(@Param("email") String email);
}
