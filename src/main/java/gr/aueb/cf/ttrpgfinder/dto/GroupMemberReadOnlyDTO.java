package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;

import java.util.UUID;

public record GroupMemberReadOnlyDTO(
        UUID userUuid,
        String username,
        GroupRole groupRole
) {
}