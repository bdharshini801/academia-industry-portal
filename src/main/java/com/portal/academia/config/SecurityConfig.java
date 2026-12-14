
package com.portal.academia.config;

import com.portal.academia.repository.UserRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserRepository userRepository) throws Exception {

        SessionAuthenticationFilter sessionFilter =
                new SessionAuthenticationFilter(userRepository);

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/admin/setup",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/error",
                    "/favicon.ico"
                ).permitAll()

                .requestMatchers("/admin/**").hasRole("ADMIN")

                .requestMatchers("/student/**").hasRole("STUDENT")

                .requestMatchers("/recruiter/**").hasRole("RECRUITER")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form.disable())

            .logout(logout -> logout.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            .addFilterAfter(
                sessionFilter,
                SecurityContextHolderFilter.class
            );

        return http.build();
    }
}
