package gr.aueb.cf.ttrpgfinder.dto;

public record UserReadOnlyDTO(
        Long id,
        String username,
        String email,
        String name,
        String surname,
        String country,
        String language
) {}
