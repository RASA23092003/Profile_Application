package com.profilecard.dto;

import com.profilecard.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() { }
    public record RegisterRequest(@NotBlank @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M} .'-]{1,79}$") String name,
            @NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(min = 8, max = 72) String password) { }
    public record LoginRequest(@NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password) { }
    public record UserResponse(Long id, String name, String email) {
        public static UserResponse from(User user) { return new UserResponse(user.getId(), user.getName(), user.getEmail()); }
    }
    public record AuthResponse(String token, UserResponse user, Object profile) { }
}
