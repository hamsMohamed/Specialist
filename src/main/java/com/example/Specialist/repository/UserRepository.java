package com.example.Specialist.repository;

import com.example.Specialist.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {


    @Query(value = "select u from User u where u.userName= :userName")
    Optional<User> findByUserName(@Param("userName") String username);


}
