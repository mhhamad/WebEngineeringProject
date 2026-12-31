package dev.webEng.project1.Services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.SignInRequest;
import dev.webEng.project1.DTO.SignUpRequest;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.DepartmentRepository;
import dev.webEng.project1.Repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

import org.springframework.security.web.context.SecurityContextRepository;

@Service
public class AuthService {

    UserRepository userRepository;
    DepartmentRepository departmentRepository;
    PasswordEncoder passwordEncoder;
    AuthenticationManager authenticationManager;
    SecurityContextRepository securityContextRepository;

    public AuthService(UserRepository userRepository, DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @Transactional
    public void regester(SignUpRequest r) {
        // regester logic
        if (userRepository.existsByEmail(r.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "email already exists");
        }

        if (userRepository.existsByUniversityId(r.University_Id())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "university id already exists");
        }

        Department department = departmentRepository.findById(r.Department_Id())
                .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + r.Department_Id()));

        User user = new User();
        user.setFullName(r.name());
        user.setEmail(r.email());
        user.setUniversityId(r.University_Id());
        user.setPasswordHash(passwordEncoder.encode(r.password()));
        user.setDepartment(department);
        if (r.role() != Role.STUDENT && r.role() != Role.FACULTY_MEMBER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Public registration only allows STUDENT or FACULTY_MEMBER");
        }
        user.setRole(r.role());

        userRepository.save(user);
    }

    public void signin(SignInRequest request, HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(),
                        request.password()));

        httpRequest.getSession(true);
        httpRequest.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context, httpRequest, httpResponse);
    }

    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();
    }
}
