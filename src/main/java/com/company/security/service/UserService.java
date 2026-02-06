package com.company.security.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.company.security.entity.PasswordPolicy;
import com.company.security.entity.User;
import com.company.security.repository.UserRepository;
import com.company.security.util.PasswordValidator;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordPolicyService policyService;

    @Autowired
    private PasswordValidator validator;

    @Autowired
    private PasswordEncoder encoder;

    public void changePassword(User user, String newPassword) {

        PasswordPolicy policy = policyService.getPolicy();
        validator.validate(newPassword, policy);

        user.setPassword(encoder.encode(newPassword));
        user.setLastPasswordChanged(LocalDate.now());

        userRepo.save(user);
    }
}

