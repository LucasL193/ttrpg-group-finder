package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import jakarta.validation.constraints.NotNull;

public record JoinRequestInsertDTO(
        @NotNull GroupRole requestedRole
) {
}
