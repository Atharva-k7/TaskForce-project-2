package com.taskforce.repository;

import com.taskforce.model.TaskUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskUpdateRepository extends JpaRepository<TaskUpdate, Integer> {
    List<TaskUpdate> findByTask_Project_ProjectIdOrderByUpdatedAtDesc(String projectId);
    List<TaskUpdate> findByTask_TaskIdOrderByUpdatedAtDesc(Integer taskId);
    List<TaskUpdate> findByUpdatedBy_EmpIdOrderByUpdatedAtDesc(String empId);
}
