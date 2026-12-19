package com.profilecard.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProfileRequest(
        @NotBlank @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M} .'-]{1,79}$") String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "^[\\p{L}\\p{N}\\p{M}\\s.,!?;:'\"()&+/#@_-]{2,160}$") String role,
        @NotBlank @Pattern(regexp = "^[\\p{L}\\p{N}\\p{M}\\s.,!?;:'\"()&+/#@_-]{2,160}$") String location,
        @NotBlank @Size(min = 20, max = 1000) @Pattern(regexp = "^[\\p{L}\\p{N}\\p{M}\\s.,!?;:'\"()&+/#@_-]{20,1000}$") String about,
        @NotEmpty @Size(max = 15) List<@NotBlank @Size(min = 2, max = 40) @Pattern(regexp = "^[\\p{L}\\p{N}\\p{M}\\s.,+#&/-]{2,40}$") String> skills,
        @Size(max = 300) @Pattern(regexp = "^$|^https://(www\\.)?linkedin\\.com/in/[A-Za-z0-9._%/-]+/?$", flags = Pattern.Flag.CASE_INSENSITIVE) String linkedinUrl,
        @Size(max = 300) @Pattern(regexp = "^$|^https://(www\\.)?github\\.com/[A-Za-z0-9._%/-]+/?$", flags = Pattern.Flag.CASE_INSENSITIVE) String githubUrl) { }
