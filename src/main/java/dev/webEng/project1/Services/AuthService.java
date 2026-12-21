package dev.webEng.project1.Services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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

@Service
public class AuthService {

    UserRepository userRepository;
    DepartmentRepository departmentRepository;
    PasswordEncoder passwordEncoder;
    AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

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
        user.setRole(Role.STUDENT);

        userRepository.save(user);
    }

    public Authentication login(SignInRequest r) {
            return authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(r.email().trim().toLowerCase(),r.password()));
    }
}
