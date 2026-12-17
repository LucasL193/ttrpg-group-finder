package gr.aueb.cf.ttrpgfinder.dto;

import java.util.UUID;

public record UserPublicDTO(
        UUID uuid,
        String username,
        String country,
        String language
) {}