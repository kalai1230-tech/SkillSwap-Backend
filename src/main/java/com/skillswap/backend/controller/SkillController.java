package com.skillswap.backend.controller;

import com.skillswap.backend.Skill;
import com.skillswap.backend.repository.SkillRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
@CrossOrigin(origins = "*")
public class SkillController {

    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    // CREATE - Add new skill
    @PostMapping
    public Skill createSkill(@RequestBody Skill skill) {
        return skillRepository.save(skill);
    }

    // READ - Get all skills
    @GetMapping
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    // UPDATE - Update skill
    @PutMapping("/{id}")
    public Skill updateSkill(@PathVariable Long id,
                             @RequestBody Skill updatedSkill) {

        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setSkillName(updatedSkill.getSkillName());
        skill.setCategory(updatedSkill.getCategory());
        skill.setDescription(updatedSkill.getDescription());

        return skillRepository.save(skill);
    }

    // DELETE - Delete skill
    @DeleteMapping("/{id}")
    public String deleteSkill(@PathVariable Long id) {

        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skillRepository.delete(skill);

        return "Skill deleted successfully!";
    }
}