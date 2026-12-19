package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

public record GameGroupInsertDTO(
        @NotBlank @Size(max = 255) String groupName,
        @NotNull @Min(2) @Max(8) Integer groupMemberLimit,
        @Size(max = 2000) String description,
        @NotNull LocalTime time,
        @NotBlank String timezone,
        @NotEmpty Set<DayOfWeek> day,
        @NotNull GameFrequency gameFrequency,
        @NotNull SessionMode mode,
        @Size(max = 255) String location,
        @NotNull Long gameSystemId,
        @NotNull UUID ownerUuid,
        @NotNull GroupRole ownerRole
) {}
