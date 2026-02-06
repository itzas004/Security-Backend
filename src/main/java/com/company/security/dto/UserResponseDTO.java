package com.company.security.dto;

import lombok.Data;

import com.company.security.entity.User;
import com.company.security.util.DataMaskingUtil;

@Data
public class UserResponseDTO {

    private String username;
    private String email;
    private String mobile;
    private String role; // 🔥 NEW

    public UserResponseDTO(User user) {
        this.username = user.getUsername();
        this.email = DataMaskingUtil.maskEmail(user.getEmail());
        this.mobile = DataMaskingUtil.maskMobile(user.getMobile());
        this.role = user.getRole(); // 🔥 IMPORTANT
    }
}

