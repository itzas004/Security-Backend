package com.company.security.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.company.security.dto.PasswordPolicyDTO;
import com.company.security.entity.PasswordPolicy;
import com.company.security.repository.PasswordPolicyRepository;

@Service
public class PasswordPolicyService {

    @Autowired
    private PasswordPolicyRepository repo;

    public PasswordPolicy getPolicy() {
        return repo.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                    new RuntimeException("Password policy not configured"));
    }

    public PasswordPolicy savePolicy(PasswordPolicy incoming) {

        PasswordPolicy existing = getPolicy(); // fetch existing row

        existing.setMinLength(incoming.getMinLength());
        existing.setUppercaseRequired(incoming.isUppercaseRequired());
        existing.setLowercaseRequired(incoming.isLowercaseRequired());
        existing.setNumberRequired(incoming.isNumberRequired());
        existing.setSpecialCharRequired(incoming.isSpecialCharRequired());
        existing.setPasswordExpiryDays(incoming.getPasswordExpiryDays());
        existing.setSessionTimeoutMinutes(incoming.getSessionTimeoutMinutes());

        return repo.save(existing); // ✅ UPDATE
    }


    public PasswordPolicyDTO toDTO(PasswordPolicy policy) {

        PasswordPolicyDTO dto = new PasswordPolicyDTO();
        dto.setMinLength(policy.getMinLength());
        dto.setUppercaseRequired(policy.isUppercaseRequired());
        dto.setLowercaseRequired(policy.isLowercaseRequired());
        dto.setNumberRequired(policy.isNumberRequired());
        dto.setSpecialCharRequired(policy.isSpecialCharRequired());
        dto.setPasswordExpiryDays(policy.getPasswordExpiryDays());
        dto.setSessionTimeoutMinutes(policy.getSessionTimeoutMinutes());

        return dto;
    }

    public PasswordPolicyDTO getPolicyDTO() {
        return toDTO(getPolicy());
    }
}


