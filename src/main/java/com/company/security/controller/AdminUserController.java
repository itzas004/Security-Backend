package com.company.security.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.security.dto.UserCreateRequest;
import com.company.security.dto.UserResponseDTO;
import com.company.security.entity.PasswordPolicy;
import com.company.security.entity.User;
import com.company.security.repository.UserRepository;
import com.company.security.service.PasswordPolicyService;
import com.company.security.util.PasswordValidator;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private PasswordPolicyService policyService;
    
    @Autowired
    private PasswordValidator passwordValidator;
    
    @GetMapping
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .filter(u -> "USER".equals(u.getRole()))
                .map(UserResponseDTO::new)
                .toList();
    }

//    @PostMapping
//    public ResponseEntity<?> createUser(@RequestBody UserCreateRequest req) {
//
//        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
//            return ResponseEntity.badRequest().body("USERNAME_EXISTS");
//        }
//
//        User user = new User();
//        user.setUsername(req.getUsername());
//        user.setEmail(req.getEmail());
//        user.setMobile(req.getMobile());
//        user.setPassword(passwordEncoder.encode(req.getPassword()));
//        user.setRole("USER"); // 🔥 VERY IMPORTANT
//        
//        user.setForcePasswordChange(true);
//        user.setLastPasswordChanged(LocalDate.now());
//
//        userRepository.save(user);
//        return ResponseEntity.ok("USER_CREATED");
//    }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody UserCreateRequest req) {

        // 🔴 Username uniqueness
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity
                    .badRequest()
                    .body("USERNAME_EXISTS");
        }

        // 🔥 PASSWORD POLICY VALIDATION (IMPORTANT)
        PasswordPolicy policy = policyService.getPolicy();
        try {
            passwordValidator.validate(req.getPassword(), policy);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .badRequest()
                    .body(ex.getMessage()); // 👈 VERY IMPORTANT
        }
//        passwordValidator.validate(req.getPassword(), policy);

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        user.setRole("USER");

        // 🔐 Encode password
        user.setPassword(passwordEncoder.encode(req.getPassword()));

        // 🔥 FORCE PASSWORD CHANGE ON FIRST LOGIN
        user.setForcePasswordChange(true);

        // 🔥 Set old date so expiry logic always triggers
        user.setLastPasswordChanged(
                LocalDate.now().minusYears(10)
        );

        userRepository.save(user);

        return ResponseEntity.ok("USER_CREATED");
    }

    @PostMapping("/force-expire/{username}")
    public ResponseEntity<?> forcePasswordExpire(
            @PathVariable String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setLastPasswordChanged(LocalDate.now().minusYears(10));
        userRepository.save(user);

        return ResponseEntity.ok("PASSWORD_EXPIRED_FOR_USER");
    }
}
