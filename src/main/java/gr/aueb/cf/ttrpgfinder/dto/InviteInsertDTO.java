package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record InviteInsertDTO(
        @NotNull UUID userUuid,     // ο user που καλείται
        @NotNull GroupRole offeredRole
) {
}