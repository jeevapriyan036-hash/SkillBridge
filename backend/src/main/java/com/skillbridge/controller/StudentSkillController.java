package com.skillbridge.controller;

import com.skillbridge.dto.skill.AddStudentSkillRequest;
import com.skillbridge.dto.skill.StudentSkillDto;
import com.skillbridge.dto.skill.UpdateStudentSkillRequest;
import com.skillbridge.security.AuthUser;
import com.skillbridge.service.StudentSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student-skills")
public class StudentSkillController {

    private final StudentSkillService studentSkillService;

    public StudentSkillController(StudentSkillService studentSkillService) {
        this.studentSkillService = studentSkillService;
    }

    @GetMapping
    public ResponseEntity<List<StudentSkillDto>> getMySkills(@AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(studentSkillService.getStudentSkills(user.getId()));
    }

    @PostMapping
    public ResponseEntity<StudentSkillDto> addSkill(@AuthenticationPrincipal AuthUser user,
                                                    @Valid @RequestBody AddStudentSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentSkillService.addSkill(user.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentSkillDto> updateSkill(@AuthenticationPrincipal AuthUser user,
                                                       @PathVariable Long id,
                                                       @Valid @RequestBody UpdateStudentSkillRequest request) {
        return ResponseEntity.ok(studentSkillService.updateSkill(user.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(@AuthenticationPrincipal AuthUser user,
                                            @PathVariable Long id) {
        studentSkillService.deleteSkill(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
