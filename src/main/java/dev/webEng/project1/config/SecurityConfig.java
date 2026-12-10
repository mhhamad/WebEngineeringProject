package dev.webEng.project1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.requestMatchers("/test").permitAll()
                .requestMatchers("/search", "/search/**").hasRole("USER")
                .anyRequest().permitAll())

        ;

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = User.builder()
                .username("testuser")
                .password(passwordEncoder.encode("password123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
/*
 * @Configuration
 * public class SecurityConfig {
 * 
 * @Bean
 * public SecurityFilterChain securityFilterChain(HttpSecurity http)
 * throws Exception {
 * 
 * http
 * .authorizeHttpRequests(auth -> auth
 * .requestMatchers("/test").permitAll()
 * .requestMatchers("/search", "/search/**").hasRole("USER")
 * .anyRequest().permitAll()
 * )
 * .formLogin(Customizer.withDefaults());
 * 
 * return http.build();
 * }
 * 
 * @Bean
 * public UserDetailsService userDetailsService(
 * PasswordEncoder passwordEncoder) {
 * 
 * UserDetails user = User.builder()
 * .username("testuser")
 * .password(passwordEncoder.encode("password123"))
 * .roles("USER")
 * .build();
 * 
 * return new InMemoryUserDetailsManager(user);
 * }
 * 
 * @Bean
 * public PasswordEncoder passwordEncoder() {
 * return new BCryptPasswordEncoder();
 * }
 * }
 */