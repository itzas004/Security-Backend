package com.company.security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.company.security.entity.PasswordPolicy;
import com.company.security.repository.PasswordPolicyRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PasswordPolicyRepository policyRepo;

    @Override
    public void run(String... args) {

        if (policyRepo.count() == 0) {
            PasswordPolicy policy = new PasswordPolicy();
            policy.setMinLength(8);
            policy.setUppercaseRequired(true);
            policy.setLowercaseRequired(true);
            policy.setNumberRequired(true);
            policy.setSpecialCharRequired(true);
            policy.setPasswordExpiryDays(90);
            policy.setSessionTimeoutMinutes(15);

            policyRepo.save(policy);
        }
    }
    
}

