package com.company.security.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.security.dto.ChangePasswordRequest;
import com.company.security.dto.LoginRequest;
import com.company.security.dto.UserResponseDTO;
import com.company.security.entity.PasswordPolicy;
import com.company.security.entity.User;
import com.company.security.repository.UserRepository;
import com.company.security.service.PasswordPolicyService;
import com.company.security.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordPolicyService policyService;

    /* ===============================
       LOGIN
       =============================== */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔐 Password check
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("INVALID_CREDENTIALS");
        }

        PasswordPolicy policy = policyService.getPolicy();
        if (user.isForcePasswordChange()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("PASSWORD_CHANGE_REQUIRED");
        }

        // 🔥 PASSWORD EXPIRY CHECK (BEFORE SESSION)
        long days = ChronoUnit.DAYS.between(
                user.getLastPasswordChanged(),
                LocalDate.now());

        if (days > policy.getPasswordExpiryDays()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("PASSWORD_EXPIRED");
        }

        // 🔥 ROLE NULL SAFETY
        String role = user.getRole() != null ? user.getRole() : "USER";

        // ================================
        // ✅ SPRING SECURITY AUTHENTICATION
        // ================================
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getUsername(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // ================================
        // ✅ SESSION CREATION
        // ================================
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute("USERNAME", user.getUsername());
        session.setAttribute("ROLE", role);
        session.setMaxInactiveInterval(policy.getSessionTimeoutMinutes() * 60);

        // Store security context
        session.setAttribute(
                "SPRING_SECURITY_CONTEXT",
                SecurityContextHolder.getContext()
        );

        return ResponseEntity.ok("LOGIN_SUCCESS");
    }

    /* ===============================
       PROFILE
       =============================== */
    @GetMapping("/profile")
    public UserResponseDTO profile(HttpServletRequest request) {
        User user = getLoggedInUser(request);
        return new UserResponseDTO(user);
    }

    /* ===============================
       CHANGE PASSWORD (SESSION BASED)
       =============================== */
//    @PostMapping("/change-password")
//    public ResponseEntity<?> changePassword(
//            @RequestBody ChangePasswordRequest request,
//            HttpServletRequest httpRequest) {
//
//        User user = getLoggedInUser(httpRequest);
//
//        if (!passwordEncoder.matches(
//                request.getOldPassword(),
//                user.getPassword())) {
//            return ResponseEntity
//                    .status(HttpStatus.UNAUTHORIZED)
//                    .body("OLD_PASSWORD_INVALID");
//        }
//
//        userService.changePassword(user, request.getNewPassword());
//        return ResponseEntity.ok("PASSWORD_CHANGED_SUCCESS");
//    }
//    @PostMapping("/change-password")
//    public ResponseEntity<?> changePassword(
//            @RequestBody ChangePasswordRequest request) {
//
//        User user = userRepository.findByUsername(request.getUsername())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // 🔐 Verify old password
//        if (!passwordEncoder.matches(
//                request.getOldPassword(),
//                user.getPassword())) {
//            return ResponseEntity
//                    .status(HttpStatus.UNAUTHORIZED)
//                    .body("OLD_PASSWORD_INVALID");
//        }
//
//        // ✅ Change password
//        userService.changePassword(user, request.getNewPassword());
//
//        // 🔥 Clear force-change flag
//        user.setForcePasswordChange(false);
//        userRepository.save(user);
//
//        return ResponseEntity.ok("PASSWORD_CHANGED_SUCCESS");
//    }
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔐 Verify old password
        if (!passwordEncoder.matches(
                request.getOldPassword(),
                user.getPassword())) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("OLD_PASSWORD_INVALID");
        }

        // 🔥 PASSWORD POLICY VALIDATION (IMPORTANT)
        try {
            userService.changePassword(user, request.getNewPassword());
        } catch (RuntimeException ex) {
            // 👇 Policy violation message
            return ResponseEntity
                    .badRequest()
                    .body(ex.getMessage());
        }

        // 🔥 Clear force-change flag
        user.setForcePasswordChange(false);
        userRepository.save(user);

        return ResponseEntity.ok("PASSWORD_CHANGED_SUCCESS");
    }




    /* ===============================
       LOGOUT
       =============================== */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("LOGOUT_SUCCESS");
    }

    /* ===============================
       SESSION STATUS
       =============================== */
    @GetMapping("/session-status")
    public ResponseEntity<?> sessionStatus(HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("SESSION_EXPIRED");
        }

        return ResponseEntity.ok(
                Map.of(
                        "authenticated", true,
                        "username", session.getAttribute("USERNAME"),
                        "role", session.getAttribute("ROLE"),
                        "lastAccessed", session.getLastAccessedTime()
                )
        );
    }

    /* ===============================
       HELPER METHOD
       =============================== */
    private User getLoggedInUser(HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new RuntimeException("Session expired");
        }

        String username = (String) session.getAttribute("USERNAME");

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

/* ===============================
LOGIN
=============================== */
//@PostMapping("/login")
//public ResponseEntity<?> login(
//     @RequestBody LoginRequest request,
//     HttpServletRequest httpRequest) {
//
// User user = userRepository.findByUsername(request.getUsername())
//         .orElseThrow(() -> new RuntimeException("User not found"));
//
// if (!passwordEncoder.matches(
//         request.getPassword(),
//         user.getPassword())) {
//     return ResponseEntity
//             .status(HttpStatus.UNAUTHORIZED)
//             .body("INVALID_CREDENTIALS");
// }
//
// // create session
// HttpSession session = httpRequest.getSession(true);
// session.setAttribute("USERNAME", user.getUsername());
//
// // password expiry check
// PasswordPolicy policy = policyService.getPolicy();
// long days = ChronoUnit.DAYS.between(
//         user.getLastPasswordChanged(),
//         LocalDate.now());
//
// if (days > policy.getPasswordExpiryDays()) {
//     return ResponseEntity
//             .status(HttpStatus.FORBIDDEN)
//             .body("PASSWORD_EXPIRED");
// }
//
// return ResponseEntity.ok("LOGIN_SUCCESS");
//}

