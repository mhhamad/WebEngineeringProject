package dev.webEng.project1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.security.CurrentUserFilter;

@Configuration
public class SecurityConfig {

    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository userRepository) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .addFilterAfter(new CurrentUserFilter(userRepository), SecurityContextHolderFilter.class)
                // Sign-in: the user is kept in the HttpSession. Signed-out visitors are sent to /login
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/home", true)
                        // a refused form is shown again with the reason
                        .failureHandler((request, response, refused) -> {
                            request.setAttribute("error", refused instanceof DisabledException
                                    ? "This account is blocked" : "Invalid email or password");
                            request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
                        }))
                // POST /logout invalidates the session
                .logout(logout -> logout.logoutSuccessUrl("/login"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/signup", "/WEB-INF/views/**", "/css/**", "/error").permitAll()
                        .requestMatchers("/admin/resources/**", "/admin/reservations/**")
                        .hasAnyRole("SYSTEM_ADMIN", "LAB_ADMIN")
                        .requestMatchers("/admin/**").hasRole("SYSTEM_ADMIN")
                        .requestMatchers("/reservations/**").hasAnyRole("STUDENT", "FACULTY_MEMBER")
                        .anyRequest().authenticated())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
