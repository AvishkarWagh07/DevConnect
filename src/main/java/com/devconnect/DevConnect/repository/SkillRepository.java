package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // skills come in as plain names from the request, reuse the row if it already exists
    Optional<Skill> findByNameIgnoreCase(String name);

}
