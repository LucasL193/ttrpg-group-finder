package gr.aueb.cf.ttrpgfinder.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record OwnershipTransferDTO(
        @NotNull UUID newOwnerUuid
) {
}
