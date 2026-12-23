package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record JoinRequestInsertDTO(
        @NotNull UUID userUuid,     // προσωρινό, μέχρι να μπει το Security
        @NotNull GroupRole requestedRole
) {
}
