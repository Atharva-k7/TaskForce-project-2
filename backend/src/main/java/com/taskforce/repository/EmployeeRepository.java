package com.taskforce.repository;

// ── Employee Repository ──────────────────────────────────────
import com.taskforce.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {
    Optional<Employee> findByLoginId(String loginId);
    boolean existsByLoginId(String loginId);
}
