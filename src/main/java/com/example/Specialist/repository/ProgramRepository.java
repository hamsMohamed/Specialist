package com.example.Specialist.repository;

import com.example.Specialist.entity.HookQuestion;
import com.example.Specialist.entity.Program;
import com.example.Specialist.entity.Services;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProgramRepository extends JpaRepository<Program,Long> {

    @Query("SELECT p.name FROM Program p ORDER BY p.name ASC")
    List<String> findAllProgramNames();

    @Query("SELECT p FROM Program p LEFT JOIN FETCH p.hookQuestionList ")
    List<Program> findAllProgramsWithHookQuestions();

    @Query(value = "select p from Program p where p.name= :name ")
    Optional<Program> findByServiceName(@Param("name") String name);

    @Query("SELECT hq FROM Program p " +
            "JOIN p.hookQuestionList hq " +
            "WHERE LOWER(p.name) = LOWER(:programName)")
    List<HookQuestion> findHookQuestionsByProgramName(@Param("programName") String programName);
}
