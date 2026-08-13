package com.taskforce.repository;

import com.taskforce.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {
    @Query("SELECT p FROM Project p JOIN p.members m WHERE m.empId = :empId")
    List<Project> findByMemberEmpId(String empId);
}
