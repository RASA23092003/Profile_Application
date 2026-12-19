package com.profilecard.controller;

import com.profilecard.dto.AuthDtos.AuthResponse;
import com.profilecard.dto.AuthDtos.LoginRequest;
import com.profilecard.dto.AuthDtos.RegisterRequest;
import com.profilecard.dto.AuthDtos.UserResponse;
import com.profilecard.dto.ProfileResponse;
import com.profilecard.exception.ApiException;
import com.profilecard.model.User;
import com.profilecard.repository.ProfileRepository;
import com.profilecard.repository.UserRepository;
import com.profilecard.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    public AuthController(UserRepository users, ProfileRepository profiles, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.profiles = profiles; this.encoder = encoder; this.jwt = jwt;
    }
    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        User user = users.save(new User(request.name().trim(), email, encoder.encode(request.password())));
        return response(user);
    }
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!encoder.matches(request.password(), user.getPasswordHash())) throw new BadCredentialsException("Invalid credentials");
        return response(user);
    }
    private AuthResponse response(User user) {
        var profile = profiles.findByUserId(user.getId()).map(ProfileResponse::from).orElse(null);
        return new AuthResponse(jwt.createToken(user.getId()), UserResponse.from(user), profile);
    }
}
