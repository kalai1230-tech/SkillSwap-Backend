package com.skillswap.backend.repository;

import com.skillswap.backend.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {

}