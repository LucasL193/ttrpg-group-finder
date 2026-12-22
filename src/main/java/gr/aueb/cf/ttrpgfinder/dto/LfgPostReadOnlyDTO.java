package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.Experience;
import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.LfgRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record LfgPostReadOnlyDTO(
        UUID uuid,
        UUID userUuid,
        String username,
        String country,
        String language,
        List<GameSystemReadOnlyDTO> gameSystems,
        GameFrequency gameFrequency,
        Experience experience,
        LfgRole lfgRole,
        String timezone,
        String description,
        Set<SessionMode> modes,
        String location,
        Set<DayOfWeek> days
) {}
