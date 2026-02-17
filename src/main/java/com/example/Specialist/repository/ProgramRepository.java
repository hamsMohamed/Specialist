package com.example.Specialist.repository;

import com.example.Specialist.entity.Program;
import com.example.Specialist.entity.Services;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProgramRepository extends JpaRepository<Program,Long> {


}
