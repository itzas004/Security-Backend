package com.company.security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import com.company.security.service.PasswordPolicyService;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SessionConfig {

    @Autowired
    private PasswordPolicyService policyService;

    @Bean
    public HttpSessionListener httpSessionListener() {

        return new HttpSessionListener() {

            @Override
            public void sessionCreated(HttpSessionEvent se) {
                int timeoutMinutes = policyService
                        .getPolicy()
                        .getSessionTimeoutMinutes();

                se.getSession().setMaxInactiveInterval(timeoutMinutes * 60);
            }
        };
    }
}


