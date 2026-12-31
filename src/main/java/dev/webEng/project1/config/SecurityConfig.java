package dev.webEng.project1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import dev.webEng.project1.security.WebUserDetailsService;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/Auth/signup").permitAll()
                        .requestMatchers("/api/Auth/signin").permitAll()
                        .requestMatchers("/api/faculties/*/departments","/api/faculties").permitAll()
                        .requestMatchers("/login", "/signup", "/WEB-INF/views/**").permitAll()
                        .requestMatchers("/index.html").permitAll()// testing
                        .requestMatchers("/admin/reference/**").hasRole("SYSTEM_ADMIN")
                        .requestMatchers("/admin/resources/**").hasAnyRole("SYSTEM_ADMIN", "LAB_ADMIN")
                        .requestMatchers("/api/users/me").authenticated()
                        .requestMatchers("/api/reservations", "/api/reservations/**")
                        .hasAnyRole("STUDENT", "FACULTY_MEMBER")
                        .requestMatchers("/api/admin/**", "/api/lab-admin/**")
                        .hasAnyRole("SYSTEM_ADMIN", "LAB_ADMIN")
                        .requestMatchers("/api/users/**").hasRole("SYSTEM_ADMIN")
                        .requestMatchers("/api/departments/**").hasRole("SYSTEM_ADMIN")
                        .requestMatchers("/api/faculties/**").hasRole("SYSTEM_ADMIN")
                        .anyRequest().authenticated())

        ;

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            WebUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

}
