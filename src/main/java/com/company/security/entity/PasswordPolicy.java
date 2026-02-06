package com.company.security.entity;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class PasswordPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int minLength;
    private boolean uppercaseRequired;
    private boolean lowercaseRequired;
    private boolean numberRequired;
    private boolean specialCharRequired;

    private int passwordExpiryDays;
    private int sessionTimeoutMinutes;
}
