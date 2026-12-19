package gr.aueb.cf.ttrpgfinder.mapper;

import gr.aueb.cf.ttrpgfinder.dto.GameGroupInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameGroupReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.dto.GroupMemberReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashSet;

@Component
public class GameGroupMapper {

    public GameGroup toEntity(GameGroupInsertDTO dto, User owner, GameSystem gameSystem) {
        GameGroup group = new GameGroup();
        group.setGroupName(dto.groupName());
        group.setGroupMemberLimit(dto.groupMemberLimit());
        group.setDescription(dto.description());
        group.setTime(dto.time());
        group.setTimezone(ZoneId.of(dto.timezone()));
        group.setDay(new HashSet<>(dto.day()));
        group.setGameFrequency(dto.gameFrequency());
        group.setMode(dto.mode());
        group.setLocation(dto.location());
        group.setOwner(owner);
        group.setGameSystem(gameSystem);
        return group;
    }

    public GameGroupReadOnlyDTO toReadOnlyDTO(GameGroup group) {
        return new GameGroupReadOnlyDTO(
                group.getUuid(),
                group.getGroupName(),
                group.getGroupMemberLimit(),
                group.getDescription(),
                group.getTime(),
                group.getTimezone().getId(),
                new HashSet<>(group.getDay()),
                group.getGameFrequency(),
                group.getMode(),
                group.getLocation(),
                group.getGameSystem().getId(),
                group.getGameSystem().getName(),
                group.getOwner().getUuid(),
                group.getOwner().getUsername(),
                group.getMembers().stream()
                        .sorted(Comparator.comparing(GroupMember::getCreatedAt))
                        .map(this::toMemberDTO)
                        .toList()
        );
    }

    private GroupMemberReadOnlyDTO toMemberDTO(GroupMember member) {
        return new GroupMemberReadOnlyDTO(
                member.getUser().getUuid(),
                member.getUser().getUsername(),
                member.getGroupRole()
        );
    }
}
