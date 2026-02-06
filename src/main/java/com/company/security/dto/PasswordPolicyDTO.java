package com.company.security.dto;

import lombok.Data;

@Data
public class PasswordPolicyDTO {

    private int minLength;
    private boolean uppercaseRequired;
    private boolean lowercaseRequired;
    private boolean numberRequired;
    private boolean specialCharRequired;

    private int passwordExpiryDays;
    private int sessionTimeoutMinutes;
}

