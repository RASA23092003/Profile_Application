package com.profilecard.dto;

import jakarta.validation.constraints.NotNull;

public final class ConnectionDtos {
    private ConnectionDtos() { }
    public record Request(@NotNull Long profileId) { }
    public record Acknowledgement(String requestId, String status, String message) { }
    public record ConnectionResponse(Long id, ProfileResponse profile, String status, String direction) { }
}
