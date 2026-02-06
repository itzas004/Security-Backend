package com.company.security.util;

import org.springframework.stereotype.Component;

import com.company.security.entity.PasswordPolicy;

@Component
public class PasswordValidator {

    public void validate(String password, PasswordPolicy policy) {

        if (password == null)
            throw new RuntimeException("Password cannot be null");

        if (password.length() < policy.getMinLength())
            throw new RuntimeException("Min length violated");

        if (policy.isUppercaseRequired() &&
            !password.matches(".*[A-Z].*"))
            throw new RuntimeException("Uppercase required");

        if (policy.isLowercaseRequired() &&
            !password.matches(".*[a-z].*"))
            throw new RuntimeException("Lowercase required");

        if (policy.isNumberRequired() &&
            !password.matches(".*\\d.*"))
            throw new RuntimeException("Number required");

        if (policy.isSpecialCharRequired() &&
            !password.matches(".*[^a-zA-Z0-9].*"))
            throw new RuntimeException("Special character required");
    }
}

