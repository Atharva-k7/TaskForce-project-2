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
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired private ProjectRepository  projectRepo;
    @Autowired private EmployeeRepository empRepo;
    @Autowired private TaskRepository     taskRepo;
    @Autowired private JwtUtil            jwtUtil;

    @GetMapping
    public ResponseEntity<?> getMyProjects(@RequestHeader("Authorization") String auth) {
        String empId = jwtUtil.extractEmpId(auth.substring(7));
        return ResponseEntity.ok(projectRepo.findByMemberEmpId(empId).stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProject(@PathVariable String id) {
        return projectRepo.findById(id).map(p -> ResponseEntity.ok(toDto(p))).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createProject(@Valid @RequestBody ProjectRequest req,
                                           @RequestHeader("Authorization") String auth) {
        String empId = jwtUtil.extractEmpId(auth.substring(7));
        Employee creator = empRepo.findById(empId).orElseThrow();
        if (projectRepo.existsById(req.getProjectId()))
            return ResponseEntity.badRequest().body(Map.of("error", "Project ID already exists"));

        Project project = Project.builder()
            .projectId(req.getProjectId()).projectName(req.getProjectName())
            .projectDescription(req.getProjectDescription())
            .startDate(LocalDate.parse(req.getStartDate()))
            .endDate(LocalDate.parse(req.getEndDate()))
            .createdBy(creator).members(new ArrayList<>(List.of(creator)))
            .build();
        projectRepo.save(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(project));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<?> addMember(@PathVariable String id, @RequestBody Map<String, String> body) {
        Project project = projectRepo.findById(id).orElseThrow();
        Employee emp = empRepo.findById(body.get("empId")).orElseThrow();
        boolean already = project.getMembers().stream().anyMatch(m -> m.getEmpId().equals(emp.getEmpId()));
        if (already) return ResponseEntity.badRequest().body(Map.of("error", "Employee already in project"));
        project.getMembers().add(emp);
        projectRepo.save(project);
        return ResponseEntity.ok(Map.of("message", "Member added"));
    }

    private Map<String, Object> toDto(Project p) {
        List<Task> tasks = taskRepo.findByProject_ProjectId(p.getProjectId());
        Map<String, Object> dto = new HashMap<>();
        dto.put("projectId",          p.getProjectId());
        dto.put("projectName",        p.getProjectName());
        dto.put("projectDescription", p.getProjectDescription());
        dto.put("startDate",          p.getStartDate());
        dto.put("endDate",            p.getEndDate());
        dto.put("createdBy",          p.getCreatedBy() != null ? p.getCreatedBy().getEmpName() : "");
        dto.put("totalTasks",         tasks.size());
        dto.put("doneTasks",          tasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.Done).count());
        dto.put("inProgressTasks",    tasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.InProgress).count());
        dto.put("postponedTasks",     tasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.Postponed).count());
        dto.put("members", p.getMembers().stream().map(m -> Map.of(
            "empId", m.getEmpId(), "empName", m.getEmpName(), "loginId", m.getLoginId()
        )).collect(Collectors.toList()));
        return dto;
    }

    public static class ProjectRequest {
        @NotBlank private String projectId;
        @NotBlank private String projectName;
        private String projectDescription;
        @NotBlank private String startDate;
        @NotBlank private String endDate;

        public String getProjectId()          { return projectId; }
        public String getProjectName()        { return projectName; }
        public String getProjectDescription() { return projectDescription; }
        public String getStartDate()          { return startDate; }
        public String getEndDate()            { return endDate; }
        public void setProjectId(String v)          { this.projectId = v; }
        public void setProjectName(String v)        { this.projectName = v; }
        public void setProjectDescription(String v) { this.projectDescription = v; }
        public void setStartDate(String v)          { this.startDate = v; }
        public void setEndDate(String v)            { this.endDate = v; }
    }
}
