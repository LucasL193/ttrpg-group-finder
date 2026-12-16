package gr.aueb.cf.ttrpgfinder.dto;

public record UserPublicDTO(
        Long id,
        String username,
        String country,
        String language
) {}