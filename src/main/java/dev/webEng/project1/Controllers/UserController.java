package dev.webEng.project1.Controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import dev.webEng.project1.DTO.ProfileUpdateRequest;
import dev.webEng.project1.DTO.UserResponse;
import dev.webEng.project1.DTO.UserUpdateRequest;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Services.UserService;
import dev.webEng.project1.security.WebUserDetails;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal WebUserDetails principal) {
        User user = userService.getUser(principal.getUser().getId());
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @AuthenticationPrincipal WebUserDetails principal,
            @Valid @RequestBody ProfileUpdateRequest request) {
        User user = userService.updateCurrentUser(principal.getUser().getId(), request);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getUsers() {
        List<UserResponse> users = userService.getUsers().stream()
                .map(UserResponse::from)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long userId) {
        User user = userService.getUser(userId);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request) {
        User user = userService.updateUser(userId, request);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PatchMapping("/{userId}/block")
    public ResponseEntity<UserResponse> blockUser(@PathVariable Long userId) {
        User user = userService.blockUser(userId);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PatchMapping("/{userId}/unblock")
    public ResponseEntity<UserResponse> unblockUser(@PathVariable Long userId) {
        User user = userService.unblockUser(userId);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
