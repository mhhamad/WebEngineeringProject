package dev.webEng.project1.Controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.webEng.project1.DTO.SignInRequest;
import dev.webEng.project1.DTO.SignUpRequest;
import dev.webEng.project1.DTO.UserResponse;
import dev.webEng.project1.Services.AuthService;
import dev.webEng.project1.security.WebUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/Auth")
public class AuthController {
    AuthService authService;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(AuthService authService, SecurityContextRepository securityContextRepository) {
        this.authService = authService;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/signup")
    public void signup(@Valid @RequestBody SignUpRequest r) {
        authService.regester(r);
    }

    @PostMapping("/signin")
    public void signin(@Valid @RequestBody SignInRequest r, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authService.login(r);

        SecurityContext sc = SecurityContextHolder.createEmptyContext();
        sc.setAuthentication(auth);

        SecurityContextHolder.setContext(sc);

        securityContextRepository.saveContext(sc, request, response);
    }

    @PostMapping("/Logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // Authenticated
        HttpSession session = request.getSession(false);
        if (session != null)
            session.invalidate();

        SecurityContextHolder.clearContext();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal WebUserDetails principal) {
        // return user info
        // Authenticated
        return ResponseEntity.ok(UserResponse.from(principal.getUser()));
    }

}
