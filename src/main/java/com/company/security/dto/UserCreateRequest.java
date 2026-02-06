package com.company.security.dto;

import lombok.Data;



public class UserCreateRequest {

    private String username;
    private String email;
    private String mobile;
    private String password;

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getPassword() {
        return password;
    }
}
