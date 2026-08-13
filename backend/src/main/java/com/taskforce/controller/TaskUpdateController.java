package com.taskforce.controller;

import com.taskforce.model.*;
import com.taskforce.repository.*;
import com.taskforce.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/updates")
public class TaskUpdateController {

    @Autowired private TaskUpdateRepository updateRepo;
    @Autowired private TaskRepository       taskRepo;
    @Autowired private EmployeeRepository   empRepo;
    @Autowired private JwtUtil              jwtUtil;

    @GetMapping
    public ResponseEntity<?> getUpdates(@RequestParam(required = false) String projectId,
                                        @RequestParam(required = false) Integer taskId) {
        List<TaskUpdate> updates;
        if (projectId != null)
            updates = updateRepo.findByTask_Project_ProjectIdOrderByUpdatedAtDesc(projectId);
        else if (taskId != null)
            updates = updateRepo.findByTask_TaskIdOrderByUpdatedAtDesc(taskId);
        else
            updates = updateRepo.findAll();
        return ResponseEntity.ok(updates.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @PostMapping
    public ResponseEntity<?> postUpdate(@Valid @RequestBody UpdateRequest req,
                                        @RequestHeader("Authorization") String auth) {
        String empId = jwtUtil.extractEmpId(auth.substring(7));
        Task task    = taskRepo.findById(req.getTaskId()).orElseThrow();
        Employee emp = empRepo.findById(empId).orElseThrow();
        TaskUpdate update = TaskUpdate.builder()
            .task(task).updateDescription(req.getUpdateDescription()).updatedBy(emp).build();
        update = updateRepo.save(update);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(update));
    }

    private Map<String, Object> toDto(TaskUpdate u) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("updateId",          u.getUpdateId());
        dto.put("taskId",            u.getTask() != null ? u.getTask().getTaskId() : null);
        dto.put("taskName",          u.getTask() != null ? u.getTask().getTaskName() : null);
        dto.put("projectId",         u.getTask() != null && u.getTask().getProject() != null ? u.getTask().getProject().getProjectId() : null);
        dto.put("updateDescription", u.getUpdateDescription());
        dto.put("updatedBy",         u.getUpdatedBy() != null ? Map.of("empId", u.getUpdatedBy().getEmpId(), "empName", u.getUpdatedBy().getEmpName()) : null);
        dto.put("updatedAt",         u.getUpdatedAt());
        return dto;
    }

    public static class UpdateRequest {
        private Integer taskId;
        @NotBlank private String updateDescription;
        public Integer getTaskId()            { return taskId; }
        public String getUpdateDescription()  { return updateDescription; }
        public void setTaskId(Integer v)             { this.taskId = v; }
        public void setUpdateDescription(String v)   { this.updateDescription = v; }
    }
}
