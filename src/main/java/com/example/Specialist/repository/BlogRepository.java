package com.example.Specialist.repository;

import com.example.Specialist.entity.Blog;
import com.example.Specialist.entity.ContactUs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogRepository extends JpaRepository<Blog,Long> {
}
