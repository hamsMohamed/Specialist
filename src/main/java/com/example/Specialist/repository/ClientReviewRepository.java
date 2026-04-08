package com.example.Specialist.repository;

import com.example.Specialist.entity.Blog;
import com.example.Specialist.entity.ClientReview;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientReviewRepository extends JpaRepository<ClientReview,Long> {


}
