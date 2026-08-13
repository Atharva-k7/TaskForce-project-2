package com.taskforce.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "task_updates")
public class TaskUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "update_id")
    private Integer updateId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id")
    private Task task;

    @Column(name = "update_description", columnDefinition = "TEXT", nullable = false)
    private String updateDescription;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "updated_by")
    private Employee updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { this.updatedAt = LocalDateTime.now(); }

    public TaskUpdate() {}

    public Integer getUpdateId()           { return updateId; }
    public Task getTask()                  { return task; }
    public String getUpdateDescription()   { return updateDescription; }
    public Employee getUpdatedBy()         { return updatedBy; }
    public LocalDateTime getUpdatedAt()    { return updatedAt; }

    public void setUpdateId(Integer v)          { this.updateId = v; }
    public void setTask(Task v)                 { this.task = v; }
    public void setUpdateDescription(String v)  { this.updateDescription = v; }
    public void setUpdatedBy(Employee v)        { this.updatedBy = v; }
    public void setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Task task;
        private String updateDescription;
        private Employee updatedBy;

        public Builder task(Task v)                { this.task = v;               return this; }
        public Builder updateDescription(String v) { this.updateDescription = v;  return this; }
        public Builder updatedBy(Employee v)       { this.updatedBy = v;          return this; }

        public TaskUpdate build() {
            TaskUpdate u = new TaskUpdate();
            u.task = task; u.updateDescription = updateDescription; u.updatedBy = updatedBy;
            return u;
        }
    }
}
