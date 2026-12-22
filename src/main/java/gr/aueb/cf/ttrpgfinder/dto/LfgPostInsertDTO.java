package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.Experience;
import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.LfgRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.util.Set;
import java.util.UUID;

public record LfgPostInsertDTO(
        @NotNull UUID userUuid,
        @NotEmpty Set<@NotNull Long> gameSystemIds,
        @NotNull GameFrequency gameFrequency,
        Experience experience,
        @NotNull LfgRole lfgRole,
        @NotBlank String timezone,
        @Size(max = 2000) String description,
        @NotEmpty Set<@NotNull SessionMode> modes,
        @Size(max = 255) String location,
        Set<@NotNull DayOfWeek> days
) {}
