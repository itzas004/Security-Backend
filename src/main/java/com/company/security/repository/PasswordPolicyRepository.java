package com.company.security.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.company.security.entity.PasswordPolicy;

@Repository
public interface PasswordPolicyRepository
        extends JpaRepository<PasswordPolicy, Long> {
}
