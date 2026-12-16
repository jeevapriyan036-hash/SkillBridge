package com.skillbridge.controller;

import com.skillbridge.dto.role.SkillDto;
import com.skillbridge.service.CareerRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final CareerRoleService careerRoleService;

    public SkillController(CareerRoleService careerRoleService) {
        this.careerRoleService = careerRoleService;
    }

    @GetMapping
    public ResponseEntity<List<SkillDto>> getAllSkills() {
        return ResponseEntity.ok(careerRoleService.getAllSkills());
    }
}
