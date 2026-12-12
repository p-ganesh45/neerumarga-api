
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.UserProfileResponse;
import com.neerumarga.neerumarga_api.dto.UpdateProfileRequest;
import com.neerumarga.neerumarga_api.dto.FarmerResponse;

import com.neerumarga.neerumarga_api.entity.User;
import com.neerumarga.neerumarga_api.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserRepository userRepository;

    public UserProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get logged-in user's profile
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return ResponseEntity.ok(convertToResponse(user));
    }

    // Update logged-in user's profile
    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());

        User updatedUser = userRepository.save(user);

        return ResponseEntity.ok(convertToResponse(updatedUser));
    }

    // ADMIN: Get all registered farmers
    @GetMapping("/farmers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FarmerResponse>> getAllFarmers() {

        List<FarmerResponse> farmers = userRepository
                .findByRoleOrderByCreatedAtDesc("FARMER")
                .stream()
                .map(user -> new FarmerResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole(),
                        user.getCreatedAt()
                ))
                .toList();

        return ResponseEntity.ok(farmers);
    }

    // Convert User entity into safe response DTO
    private UserProfileResponse convertToResponse(User user) {

        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
