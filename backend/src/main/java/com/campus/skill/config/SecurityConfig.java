package com.campus.skill.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/user/login", "/api/user/register", "/api/user/teachers").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/api/user/students").hasAnyRole("企业", "管理员", "校级审核员")
                        .requestMatchers("/api/skill/school-verify", "/api/skill/school-pending", "/api/skill/school-pending/**").hasAnyRole("管理员", "校级审核员")
                        .requestMatchers("/api/skill/all/**").hasAnyRole("学生", "老师", "管理员", "校级审核员", "企业")
                        .requestMatchers("/api/skill/student/**").hasAnyRole("学生", "老师", "管理员", "校级审核员", "企业")
                        .requestMatchers("/api/skill/approved/**", "/api/skill/search", "/api/skill/history/**").hasAnyRole("学生", "老师", "管理员", "校级审核员", "企业")
                        .requestMatchers("/api/skill/**").hasAnyRole("学生", "老师", "管理员")
                        .requestMatchers("/api/job/**").hasAnyRole("学生", "企业", "管理员")
                        .requestMatchers("/api/credit/**").authenticated()
                        .requestMatchers("/api/admin/**").hasRole("管理员")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
