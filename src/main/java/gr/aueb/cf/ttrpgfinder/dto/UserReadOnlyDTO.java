package gr.aueb.cf.ttrpgfinder.dto;

import java.util.UUID;

public record UserReadOnlyDTO(
        UUID uuid,
        String username,
        String email,
        String name,
        String surname,
        String country,
        String language
) {}