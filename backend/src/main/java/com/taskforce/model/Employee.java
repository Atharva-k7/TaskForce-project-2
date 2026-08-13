package com.taskforce.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @Column(name = "emp_id", length = 10)
    private String empId;

    @Column(name = "emp_name", nullable = false, length = 100)
    private String empName;

    @Column(name = "login_id", unique = true, nullable = false, length = 50)
    private String loginId;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany(mappedBy = "members", fetch = FetchType.EAGER)
    private List<Project> projects = new ArrayList<>();

    @OneToMany(mappedBy = "assignedTo", fetch = FetchType.EAGER)
    private List<Task> assignedTasks = new ArrayList<>();

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Employee() {}

    public Employee(String empId, String empName, String loginId, String password) {
        this.empId = empId; this.empName = empName;
        this.loginId = loginId; this.password = password;
    }

    public String getEmpId()            { return empId; }
    public String getEmpName()          { return empName; }
    public String getLoginId()          { return loginId; }
    public String getPassword()         { return password; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Project> getProjects()  { return projects; }
    public List<Task> getAssignedTasks(){ return assignedTasks; }

    public void setEmpId(String v)          { this.empId = v; }
    public void setEmpName(String v)        { this.empName = v; }
    public void setLoginId(String v)        { this.loginId = v; }
    public void setPassword(String v)       { this.password = v; }
    public void setCreatedAt(LocalDateTime v){ this.createdAt = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String empId, empName, loginId, password;
        public Builder empId(String v)    { this.empId = v;    return this; }
        public Builder empName(String v)  { this.empName = v;  return this; }
        public Builder loginId(String v)  { this.loginId = v;  return this; }
        public Builder password(String v) { this.password = v; return this; }
        public Employee build() { return new Employee(empId, empName, loginId, password); }
    }
}
