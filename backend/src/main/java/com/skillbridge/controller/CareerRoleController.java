package com.skillbridge.controller;

import com.skillbridge.dto.role.CareerRoleDto;
import com.skillbridge.service.CareerRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class CareerRoleController {

    private final CareerRoleService careerRoleService;

    public CareerRoleController(CareerRoleService careerRoleService) {
        this.careerRoleService = careerRoleService;
    }

    @GetMapping
    public ResponseEntity<List<CareerRoleDto>> getAllRoles() {
        return ResponseEntity.ok(careerRoleService.getAllRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CareerRoleDto> getRoleById(@PathVariable Long id) {
        return ResponseEntity.ok(careerRoleService.getRoleById(id));
    }
}
