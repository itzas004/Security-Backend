package com.company.security.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.company.security.dto.PasswordPolicyDTO;
import com.company.security.entity.PasswordPolicy;
import com.company.security.service.PasswordPolicyService;
import com.company.security.util.SessionUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/admin/password-policy")
public class PasswordPolicyController {

    @Autowired
    private PasswordPolicyService service;
    
    private boolean isSessionExpired(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null;
    }

    // 🌍 PUBLIC – Read-only
    @GetMapping("/public")
    public PasswordPolicyDTO getPublicPolicy() {
        return service.getPolicyDTO();
    }

    // 🔒 ADMIN – Update policy (SESSION ENFORCED)
//    @PostMapping
//    public ResponseEntity<?> update(
//            @RequestBody PasswordPolicy policy,
//            HttpServletRequest request) {
//
//        HttpSession session = request.getSession(false);
//
//        // 🔥 SESSION TIMEOUT CHECK
//        if (SessionUtil.isSessionExpired(session)) {
//            return ResponseEntity
//                    .status(HttpStatus.UNAUTHORIZED)
//                    .body("SESSION_EXPIRED");
//        }
//
//        PasswordPolicy saved = service.savePolicy(policy);
//        return ResponseEntity.ok(service.toDTO(saved));
//    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> update(@RequestBody PasswordPolicy policy) {

        PasswordPolicy saved = service.savePolicy(policy);
        return ResponseEntity.ok(service.toDTO(saved));
    }

}

//package com.company.security.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.CrossOrigin;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.company.security.dto.PasswordPolicyDTO;
//import com.company.security.entity.PasswordPolicy;
//import com.company.security.service.PasswordPolicyService;
//
//@RestController
//@RequestMapping("/api/admin/password-policy")
//
//public class PasswordPolicyController {
//
//    @Autowired
//    private PasswordPolicyService service;
//
//    // 🌍 PUBLIC – Read-only (Dashboard use karega)
//    @GetMapping("/public")
//    public PasswordPolicyDTO getPublicPolicy() {
//        return service.getPolicyDTO();
//    }
//
//    // 🔒 ADMIN – Update policy
//    @PostMapping
//    public PasswordPolicyDTO update(@RequestBody PasswordPolicy policy) {
//        PasswordPolicy saved = service.savePolicy(policy);
//        return service.toDTO(saved);
//    }
//}
