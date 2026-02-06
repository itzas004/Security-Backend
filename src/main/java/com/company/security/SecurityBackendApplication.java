package com.company.security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class SecurityBackendApplication {

	public static void main(String[] args) {

	    System.out.println(
	        new BCryptPasswordEncoder().encode("Test@123")
	    );

	    SpringApplication.run(SecurityBackendApplication.class, args);
	}


}
