package com.profilecard.controller;

import com.profilecard.dto.ProfileRequest;
import com.profilecard.dto.ProfileResponse;
import com.profilecard.exception.ApiException;
import com.profilecard.model.Profile;
import com.profilecard.repository.ConnectionRepository;
import com.profilecard.repository.ProfileRepository;
import com.profilecard.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
@Transactional
public class ProfileController {
    private final ProfileRepository profiles;
    private final UserRepository users;
    private final ConnectionRepository connections;
    public ProfileController(ProfileRepository profiles, UserRepository users, ConnectionRepository connections) {
        this.profiles = profiles; this.users = users; this.connections = connections;
    }
    @GetMapping
    public List<ProfileResponse> all(Authentication auth) {
        Long current = userId(auth);
        return profiles.findAll().stream().filter(p -> !p.getUser().getId().equals(current)).map(ProfileResponse::from).toList();
    }
    @GetMapping("/me")
    public ProfileResponse mine(Authentication auth) {
        return profiles.findByUserId(userId(auth)).map(ProfileResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Create your profile to continue."));
    }
    @PostMapping
    public ProfileResponse create(@Valid @RequestBody ProfileRequest request, Authentication auth) {
        Long id = userId(auth);
        if (profiles.existsByUserId(id)) throw new ApiException(HttpStatus.CONFLICT, "You already have a profile. Update it instead.");
        var user = users.findById(id).orElseThrow();
        Profile profile = new Profile(user, request.name().trim(), request.email().trim().toLowerCase(), request.role().trim(),
                request.location().trim(), request.about().trim(), request.skills().stream().map(String::trim).toList(),
                blankToNull(request.linkedinUrl()), blankToNull(request.githubUrl()));
        return ProfileResponse.from(profiles.save(profile));
    }
    @PutMapping("/me")
    public ProfileResponse update(@Valid @RequestBody ProfileRequest request, Authentication auth) {
        Long id = userId(auth);
        var profile = profiles.findByUserId(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Create your profile before updating it."));
        profile.update(request.name().trim(), request.email().trim().toLowerCase(), request.role().trim(), request.location().trim(),
                request.about().trim(), request.skills().stream().map(String::trim).toList(),
                blankToNull(request.linkedinUrl()), blankToNull(request.githubUrl()));
        return ProfileResponse.from(profiles.save(profile));
    }
    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth) {
        Long id = userId(auth);
        var profile = profiles.findByUserId(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not found."));
        connections.deleteByRequesterIdOrRecipientId(id, id);
        profiles.delete(profile);
    }
    private Long userId(Authentication auth) { return users.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId(); }
    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
