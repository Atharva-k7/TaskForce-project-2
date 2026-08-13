package com.taskforce.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "subtasks")
public class Subtask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subtask_id")
    private Integer subtaskId;

    @Column(name = "subtask_name", nullable = false, length = 150)
    private String subtaskName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id")
    private Task task;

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
    private Task.TaskStatus status = Task.TaskStatus.Pending;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Subtask() {}

    public Integer getSubtaskId()       { return subtaskId; }
    public String getSubtaskName()      { return subtaskName; }
    public String getDescription()      { return description; }
    public Task getTask()               { return task; }
    public Employee getAssignedTo()     { return assignedTo; }
    public Employee getCreatedBy()      { return createdBy; }
    public LocalDate getStartDate()     { return startDate; }
    public LocalDate getEndDate()       { return endDate; }
    public Task.TaskStatus getStatus()  { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setSubtaskId(Integer v)       { this.subtaskId = v; }
    public void setSubtaskName(String v)      { this.subtaskName = v; }
    public void setDescription(String v)      { this.description = v; }
    public void setTask(Task v)               { this.task = v; }
    public void setAssignedTo(Employee v)     { this.assignedTo = v; }
    public void setCreatedBy(Employee v)      { this.createdBy = v; }
    public void setStartDate(LocalDate v)     { this.startDate = v; }
    public void setEndDate(LocalDate v)       { this.endDate = v; }
    public void setStatus(Task.TaskStatus v)  { this.status = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String subtaskName, description;
        private Task task;
        private Employee assignedTo, createdBy;
        private Task.TaskStatus status = Task.TaskStatus.Pending;

        public Builder subtaskName(String v)      { this.subtaskName = v; return this; }
        public Builder description(String v)      { this.description = v; return this; }
        public Builder task(Task v)               { this.task = v;        return this; }
        public Builder assignedTo(Employee v)     { this.assignedTo = v;  return this; }
        public Builder createdBy(Employee v)      { this.createdBy = v;   return this; }
        public Builder status(Task.TaskStatus v)  { this.status = v;      return this; }

        public Subtask build() {
            Subtask s = new Subtask();
            s.subtaskName = subtaskName; s.description = description;
            s.task = task; s.assignedTo = assignedTo;
            s.createdBy = createdBy; s.status = status;
            return s;
        }
    }
}