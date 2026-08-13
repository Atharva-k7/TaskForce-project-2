package com.taskforce.controller;

import com.taskforce.model.Employee;
import com.taskforce.repository.EmployeeRepository;
import com.taskforce.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthenticationManager authManager;
    @Autowired private EmployeeRepository empRepo;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getLoginId(), req.getPassword())
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid login ID or password"));
        }
        Employee emp = empRepo.findByLoginId(req.getLoginId()).orElseThrow();
        String token = jwtUtil.generateToken(emp.getLoginId(), emp.getEmpId(), emp.getEmpName());
        return ResponseEntity.ok(Map.of(
            "token",   token,
            "empId",   emp.getEmpId(),
            "empName", emp.getEmpName(),
            "loginId", emp.getLoginId()
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (empRepo.existsByLoginId(req.getLoginId()))
            return ResponseEntity.badRequest().body(Map.of("error", "Login ID already taken"));
        if (empRepo.existsById(req.getEmpId()))
            return ResponseEntity.badRequest().body(Map.of("error", "Employee ID already exists"));

        Employee emp = Employee.builder()
            .empId(req.getEmpId()).empName(req.getEmpName())
            .loginId(req.getLoginId()).password(passwordEncoder.encode(req.getPassword()))
            .build();
        empRepo.save(emp);
        String token = jwtUtil.generateToken(emp.getLoginId(), emp.getEmpId(), emp.getEmpName());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "token",   token,
            "empId",   emp.getEmpId(),
            "empName", emp.getEmpName(),
            "loginId", emp.getLoginId()
        ));
    }

    // ── DTOs ─────────────────────────────────────────────────
    public static class LoginRequest {
        @NotBlank private String loginId;
        @NotBlank private String password;
        public String getLoginId()  { return loginId; }
        public String getPassword() { return password; }
        public void setLoginId(String v)  { this.loginId = v; }
        public void setPassword(String v) { this.password = v; }
    }

    public static class RegisterRequest {
        @NotBlank private String empId;
        @NotBlank private String empName;
        @NotBlank private String loginId;
        @NotBlank private String password;
        public String getEmpId()    { return empId; }
        public String getEmpName()  { return empName; }
        public String getLoginId()  { return loginId; }
        public String getPassword() { return password; }
        public void setEmpId(String v)    { this.empId = v; }
        public void setEmpName(String v)  { this.empName = v; }
        public void setLoginId(String v)  { this.loginId = v; }
        public void setPassword(String v) { this.password = v; }
    }
}
