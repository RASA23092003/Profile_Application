package com.profilecard.dto;

import com.profilecard.model.Profile;
import java.util.List;

public record ProfileResponse(Long id, String name, String email, String role, String location, String about,
        List<String> skills, String linkedinUrl, String githubUrl) {
    public static ProfileResponse from(Profile profile) {
        return new ProfileResponse(profile.getId(), profile.getName(), profile.getEmail(), profile.getRole(),
                profile.getLocation(), profile.getAbout(), profile.getSkills(), profile.getLinkedinUrl(), profile.getGithubUrl());
    }
}
