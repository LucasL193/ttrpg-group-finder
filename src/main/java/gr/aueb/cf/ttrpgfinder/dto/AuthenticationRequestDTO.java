package gr.aueb.cf.ttrpgfinder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthenticationRequestDTO(
        @NotBlank String username,
        @NotBlank @Size(max = 72) String password
) {}
