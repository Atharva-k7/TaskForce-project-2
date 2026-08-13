package com.taskforce.controller;

import com.taskforce.model.*;
import com.taskforce.repository.*;
import com.taskforce.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired private TaskRepository     taskRepo;
    @Autowired private SubtaskRepository  subtaskRepo;
    @Autowired private ProjectRepository  projectRepo;
    @Autowired private EmployeeRepository empRepo;
    @Autowired private JwtUtil            jwtUtil;

    // ── GET /api/tasks?projectId=PROJ-001 ────────────────────
    @GetMapping
    public ResponseEntity<?> getTasks(
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) String status) {
        List<Task> tasks;
        if (projectId != null && status != null) {
            // Convert display string "In Progress" → enum InProgress
            Task.TaskStatus ts = Task.TaskStatus.fromDisplay(status);
            tasks = taskRepo.findByProject_ProjectIdAndStatus(projectId, ts);
        } else if (projectId != null) {
            tasks = taskRepo.findByProject_ProjectId(projectId);
        } else {
            tasks = taskRepo.findAll();
        }
        return ResponseEntity.ok(tasks.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // ── GET /api/tasks/{id} ───────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getTask(@PathVariable Integer id) {
        return taskRepo.findById(id)
                .map(t -> ResponseEntity.ok(toDto(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    // ── POST /api/tasks ───────────────────────────────────────
    @PostMapping
    public ResponseEntity<?> createTask(
            @Valid @RequestBody TaskRequest req,
            @RequestHeader("Authorization") String auth) {
        try {
            String creatorId  = jwtUtil.extractEmpId(auth.substring(7));
            Project project   = projectRepo.findById(req.getProjectId())
                    .orElseThrow(() -> new RuntimeException("Project not found: " + req.getProjectId()));
            Employee assigned = empRepo.findById(req.getAssignedToEmpId())
                    .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getAssignedToEmpId()));
            Employee creator  = empRepo.findById(creatorId)
                    .orElseThrow(() -> new RuntimeException("Creator not found: " + creatorId));

            Task task = Task.builder()
                    .taskName(req.getTaskName())
                    .description(req.getDescription())
                    .project(project)
                    .assignedTo(assigned)
                    .createdBy(creator)
                    .startDate(req.getStartDate() != null && !req.getStartDate().isEmpty()
                            ? LocalDate.parse(req.getStartDate()) : null)
                    .endDate(req.getEndDate() != null && !req.getEndDate().isEmpty()
                            ? LocalDate.parse(req.getEndDate()) : null)
                    .status(Task.TaskStatus.Pending)
                    .build();

            task = taskRepo.save(task);

            // Save subtasks if provided
            if (req.getSubtasks() != null && !req.getSubtasks().isEmpty()) {
                final Task savedTask = task;
                List<Subtask> subtasks = req.getSubtasks().stream()
                        .filter(name -> name != null && !name.trim().isEmpty())
                        .map(name -> Subtask.builder()
                                .subtaskName(name.trim())
                                .task(savedTask)
                                .createdBy(creator)
                                .status(Task.TaskStatus.Pending)
                                .build())
                        .collect(Collectors.toList());
                if (!subtasks.isEmpty()) subtaskRepo.saveAll(subtasks);
            }

            // Return fresh task with subtasks
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(toDto(taskRepo.findById(task.getTaskId()).orElse(task)));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ── PUT /api/tasks/{id}/status ────────────────────────────
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        try {
            Task task = taskRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Task not found"));
            // Convert display string to enum safely
            String statusStr = body.get("status");
            task.setStatus(Task.TaskStatus.fromDisplay(statusStr));
            if (body.containsKey("postponeReason")) {
                task.setPostponeReason(body.get("postponeReason"));
            }
            taskRepo.save(task);
            return ResponseEntity.ok(toDto(task));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── PUT /api/tasks/{id}/reassign ──────────────────────────
    @PutMapping("/{id}/reassign")
    public ResponseEntity<?> reassign(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        try {
            Task task = taskRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Task not found"));
            Employee emp = empRepo.findById(body.get("empId"))
                    .orElseThrow(() -> new RuntimeException("Employee not found: " + body.get("empId")));
            task.setAssignedTo(emp);
            taskRepo.save(task);
            return ResponseEntity.ok(toDto(task));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── DELETE /api/tasks/{id} ────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!taskRepo.existsById(id)) return ResponseEntity.notFound().build();
        taskRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Task deleted"));
    }

    // ── toDto — converts Task object to JSON-friendly Map ────
    private Map<String, Object> toDto(Task t) {
        List<Subtask> subs = subtaskRepo.findByTask_TaskId(t.getTaskId());
        Map<String, Object> dto = new HashMap<>();
        dto.put("taskId",         t.getTaskId());
        dto.put("taskName",       t.getTaskName());
        dto.put("description",    t.getDescription());
        dto.put("projectId",      t.getProject() != null ? t.getProject().getProjectId() : null);
        dto.put("assignedTo",     t.getAssignedTo() != null
                ? Map.of("empId", t.getAssignedTo().getEmpId(), "empName", t.getAssignedTo().getEmpName())
                : null);
        dto.put("createdBy",      t.getCreatedBy() != null ? t.getCreatedBy().getEmpName() : null);
        dto.put("startDate",      t.getStartDate());
        dto.put("endDate",        t.getEndDate());
        // Send display string to frontend: InProgress → "In Progress"
        dto.put("status",         t.getStatus() != null ? t.getStatus().toDisplay() : "Pending");
        dto.put("postponeReason", t.getPostponeReason());
        dto.put("subtasks", subs.stream().map(s -> Map.of(
                "subtaskId",   s.getSubtaskId(),
                "subtaskName", s.getSubtaskName(),
                "status",      s.getStatus() != null ? s.getStatus().toDisplay() : "Pending"
        )).collect(Collectors.toList()));
        return dto;
    }

    // ── Request DTO ───────────────────────────────────────────
    public static class TaskRequest {
        @NotBlank private String projectId;
        @NotBlank private String taskName;
        private String description;
        @NotBlank private String assignedToEmpId;
        private String startDate;
        private String endDate;
        private List<String> subtasks;

        public String getProjectId()       { return projectId; }
        public String getTaskName()        { return taskName; }
        public String getDescription()     { return description; }
        public String getAssignedToEmpId() { return assignedToEmpId; }
        public String getStartDate()       { return startDate; }
        public String getEndDate()         { return endDate; }
        public List<String> getSubtasks()  { return subtasks; }

        public void setProjectId(String v)       { this.projectId = v; }
        public void setTaskName(String v)        { this.taskName = v; }
        public void setDescription(String v)     { this.description = v; }
        public void setAssignedToEmpId(String v) { this.assignedToEmpId = v; }
        public void setStartDate(String v)       { this.startDate = v; }
        public void setEndDate(String v)         { this.endDate = v; }
        public void setSubtasks(List<String> v)  { this.subtasks = v; }
    }
}