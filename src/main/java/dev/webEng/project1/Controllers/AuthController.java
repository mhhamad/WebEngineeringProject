package dev.webEng.project1.Controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import jakarta.validation.Valid;

import java.io.IOException;

@RestController
@RequestMapping("/api/Auth")
public class AuthController {
    AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public void signup(@Valid @RequestBody SignUpRequest r,
            HttpServletRequest request,
            HttpServletResponse response) {
        authService.regester(r);
        authService.signin(new SignInRequest(r.email(), r.password()), request, response);
    }

    @PostMapping("/signin")
    public void signin(@Valid @RequestBody SignInRequest r, HttpServletRequest request, HttpServletResponse response) {
        authService.signin(r, request, response);
    }

    @PostMapping("/Logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        authService.logout(request);
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal WebUserDetails principal) {
        // return user info
        // Authenticated
        return ResponseEntity.ok(UserResponse.from(principal.getUser()));
    }

}
