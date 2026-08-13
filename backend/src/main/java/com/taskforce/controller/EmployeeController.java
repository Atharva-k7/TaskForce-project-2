package com.taskforce.controller;

import com.taskforce.model.*;
import com.taskforce.repository.*;
import com.taskforce.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired private EmployeeRepository empRepo;
    @Autowired private TaskRepository     taskRepo;
    @Autowired private JwtUtil            jwtUtil;

    // ── GET /api/employees  (all employees) ──────────────────
    @GetMapping
    public ResponseEntity<?> getAllEmployees() {
        return ResponseEntity.ok(
            empRepo.findAll().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    // ── GET /api/employees/{empId} ────────────────────────────
    @GetMapping("/{empId}")
    public ResponseEntity<?> getEmployee(@PathVariable String empId) {
        return empRepo.findById(empId)
            .map(e -> ResponseEntity.ok(toDto(e)))
            .orElse(ResponseEntity.notFound().build());
    }

    // ── GET /api/employees/me  (currently logged-in) ─────────
    @GetMapping("/me")
    public ResponseEntity<?> getMe(@RequestHeader("Authorization") String authHeader) {
        String empId = jwtUtil.extractEmpId(authHeader.substring(7));
        return empRepo.findById(empId)
            .map(e -> ResponseEntity.ok(toDto(e)))
            .orElse(ResponseEntity.notFound().build());
    }

    // ── Helpers ──────────────────────────────────────────────
    private Map<String, Object> toDto(Employee e) {
        List<Task> tasks = taskRepo.findByAssignedTo_EmpId(e.getEmpId());
        Map<String, Object> dto = new HashMap<>();
        dto.put("empId",    e.getEmpId());
        dto.put("empName",  e.getEmpName());
        dto.put("loginId",  e.getLoginId());
        dto.put("assignedTasks", tasks.stream().map(t -> Map.of(
            "taskId",   t.getTaskId(),
            "taskName", t.getTaskName(),
            "status",   t.getStatus().toString(),
            "projectId", t.getProject() != null ? t.getProject().getProjectId() : ""
        )).collect(Collectors.toList()));
        return dto;
    }
}
