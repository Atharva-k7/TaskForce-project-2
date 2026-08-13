package com.taskforce.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @Column(name = "project_id", length = 20)
    private String projectId;

    @Column(name = "project_name", nullable = false, length = 150)
    private String projectName;

    @Column(name = "project_description", columnDefinition = "TEXT")
    private String projectDescription;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private Employee createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "project_members",
        joinColumns = @JoinColumn(name = "project_id"),
        inverseJoinColumns = @JoinColumn(name = "emp_id")
    )
    private List<Employee> members = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Task> tasks = new ArrayList<>();

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Project() {}

    public String getProjectId()          { return projectId; }
    public String getProjectName()        { return projectName; }
    public String getProjectDescription() { return projectDescription; }
    public LocalDate getStartDate()       { return startDate; }
    public LocalDate getEndDate()         { return endDate; }
    public Employee getCreatedBy()        { return createdBy; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
    public List<Employee> getMembers()    { return members; }
    public List<Task> getTasks()          { return tasks; }

    public void setProjectId(String v)          { this.projectId = v; }
    public void setProjectName(String v)        { this.projectName = v; }
    public void setProjectDescription(String v) { this.projectDescription = v; }
    public void setStartDate(LocalDate v)       { this.startDate = v; }
    public void setEndDate(LocalDate v)         { this.endDate = v; }
    public void setCreatedBy(Employee v)        { this.createdBy = v; }
    public void setMembers(List<Employee> v)    { this.members = v; }
    public void setTasks(List<Task> v)          { this.tasks = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String projectId, projectName, projectDescription;
        private LocalDate startDate, endDate;
        private Employee createdBy;
        private List<Employee> members = new ArrayList<>();

        public Builder projectId(String v)          { this.projectId = v;          return this; }
        public Builder projectName(String v)        { this.projectName = v;        return this; }
        public Builder projectDescription(String v) { this.projectDescription = v; return this; }
        public Builder startDate(LocalDate v)       { this.startDate = v;          return this; }
        public Builder endDate(LocalDate v)         { this.endDate = v;            return this; }
        public Builder createdBy(Employee v)        { this.createdBy = v;          return this; }
        public Builder members(List<Employee> v)    { this.members = v;            return this; }

        public Project build() {
            Project p = new Project();
            p.projectId = projectId; p.projectName = projectName;
            p.projectDescription = projectDescription; p.startDate = startDate;
            p.endDate = endDate; p.createdBy = createdBy; p.members = members;
            return p;
        }
    }
}
