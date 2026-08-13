package com.taskforce.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tasks")
public class Task {

    // Java enum values match PostgreSQL enum EXACTLY — no spaces
    public enum TaskStatus {
        Pending,
        InProgress,   // stored as 'InProgress' in DB
        Done,
        Postponed;

        // Used when sending to frontend — converts InProgress → "In Progress"
        public String toDisplay() {
            return this == InProgress ? "In Progress" : name();
        }

        // Used when receiving from frontend — converts "In Progress" → InProgress
        public static TaskStatus fromDisplay(String s) {
            if (s == null) return Pending;
            switch (s.trim()) {
                case "In Progress": return InProgress;
                case "Done":        return Done;
                case "Postponed":   return Postponed;
                default:            return Pending;
            }
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Integer taskId;

    @Column(name = "task_name", nullable = false, length = 150)
    private String taskName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_to")
    private Employee assignedTo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private Employee createdBy;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TaskStatus status = TaskStatus.Pending;

    @Column(name = "postpone_reason", columnDefinition = "TEXT")
    private String postponeReason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Subtask> subtasks = new ArrayList<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<TaskUpdate> updates = new ArrayList<>();

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Task() {}

    public Integer getTaskId()            { return taskId; }
    public String getTaskName()           { return taskName; }
    public String getDescription()        { return description; }
    public Project getProject()           { return project; }
    public Employee getAssignedTo()       { return assignedTo; }
    public Employee getCreatedBy()        { return createdBy; }
    public LocalDate getStartDate()       { return startDate; }
    public LocalDate getEndDate()         { return endDate; }
    public TaskStatus getStatus()         { return status; }
    public String getPostponeReason()     { return postponeReason; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
    public List<Subtask> getSubtasks()    { return subtasks; }
    public List<TaskUpdate> getUpdates()  { return updates; }

    public void setTaskId(Integer v)        { this.taskId = v; }
    public void setTaskName(String v)       { this.taskName = v; }
    public void setDescription(String v)    { this.description = v; }
    public void setProject(Project v)       { this.project = v; }
    public void setAssignedTo(Employee v)   { this.assignedTo = v; }
    public void setCreatedBy(Employee v)    { this.createdBy = v; }
    public void setStartDate(LocalDate v)   { this.startDate = v; }
    public void setEndDate(LocalDate v)     { this.endDate = v; }
    public void setStatus(TaskStatus v)     { this.status = v; }
    public void setPostponeReason(String v) { this.postponeReason = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String taskName, description, postponeReason;
        private Project project;
        private Employee assignedTo, createdBy;
        private LocalDate startDate, endDate;
        private TaskStatus status = TaskStatus.Pending;

        public Builder taskName(String v)       { this.taskName = v;       return this; }
        public Builder description(String v)    { this.description = v;    return this; }
        public Builder project(Project v)       { this.project = v;        return this; }
        public Builder assignedTo(Employee v)   { this.assignedTo = v;     return this; }
        public Builder createdBy(Employee v)    { this.createdBy = v;      return this; }
        public Builder startDate(LocalDate v)   { this.startDate = v;      return this; }
        public Builder endDate(LocalDate v)     { this.endDate = v;        return this; }
        public Builder status(TaskStatus v)     { this.status = v;         return this; }
        public Builder postponeReason(String v) { this.postponeReason = v; return this; }

        public Task build() {
            Task t = new Task();
            t.taskName = taskName; t.description = description;
            t.project = project; t.assignedTo = assignedTo;
            t.createdBy = createdBy; t.startDate = startDate;
            t.endDate = endDate; t.status = status;
            t.postponeReason = postponeReason;
            return t;
        }
    }
}