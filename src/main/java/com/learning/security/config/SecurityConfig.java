package com.learning.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * @Configuration tells Spring that this class contains
 * application configuration and bean definitions.
 */
@Configuration
public class SecurityConfig {

    /*
     * @Bean registers the returned PasswordEncoder object
     * in the Spring application context.
     *
     * Other Spring-managed classes can inject this bean
     * using constructor injection.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {

        // BCrypt hashes passwords using a randomly generated salt.
        return new BCryptPasswordEncoder();
    }
}