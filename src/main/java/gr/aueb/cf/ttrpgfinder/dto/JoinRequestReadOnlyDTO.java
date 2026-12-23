package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;

import java.time.Instant;
import java.util.UUID;

public record JoinRequestReadOnlyDTO(
        UUID uuid,
        UUID userUuid,
        String username,
        UUID groupUuid,
        GroupRole requestedRole,
        RequestStatus status,
        Instant createdAt
) {
}