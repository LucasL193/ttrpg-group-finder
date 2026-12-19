package gr.aueb.cf.ttrpgfinder.dto;

import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record GameGroupReadOnlyDTO(
        UUID uuid,
        String groupName,
        int groupMemberLimit,
        String description,
        LocalTime time,
        String timezone,
        Set<DayOfWeek> day,
        GameFrequency gameFrequency,
        SessionMode mode,
        String location,
        Long gameSystemId,
        String gameSystemName,
        UUID ownerUuid,
        String ownerUsername,
        List<GroupMemberReadOnlyDTO> members
) {}
