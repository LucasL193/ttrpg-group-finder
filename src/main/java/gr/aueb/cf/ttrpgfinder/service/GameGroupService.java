package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.GameGroupInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameGroupReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.exception.InvalidInputException;
import gr.aueb.cf.ttrpgfinder.exception.ResourceNotFoundException;
import gr.aueb.cf.ttrpgfinder.mapper.GameGroupMapper;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import gr.aueb.cf.ttrpgfinder.repository.GameGroupRepository;
import gr.aueb.cf.ttrpgfinder.repository.GameSystemRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameGroupService {

    private final GameGroupRepository gameGroupRepository;
    private final UserRepository userRepository;
    private final GameSystemRepository gameSystemRepository;
    private final GameGroupMapper gameGroupMapper;

    @Transactional
    public GameGroupReadOnlyDTO create(GameGroupInsertDTO dto) {
        // 1. valid timezone? (e.g. Europe/Athens)
        if (!ZoneId.getAvailableZoneIds().contains(dto.timezone())) {
            throw new InvalidInputException("Invalid timezone: " + dto.timezone());
        }

        // 2. in-person groups need a location
        if (dto.mode() == SessionMode.IN_PERSON
                && (dto.location() == null || dto.location().isBlank())) {
            throw new InvalidInputException("Location is required for in-person groups");
        }

        // 3. owner exists?
        User owner = userRepository.findByUuid(dto.ownerUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

        // 4. game system exists?
        GameSystem gameSystem = gameSystemRepository.findById(dto.gameSystemId())
                .orElseThrow(() -> new ResourceNotFoundException("Game system not found"));

        // 5. build the group and add the owner as its first member
        GameGroup group = gameGroupMapper.toEntity(dto, owner, gameSystem);

        GroupMember ownerMember = new GroupMember();
        ownerMember.setUser(owner);
        ownerMember.setGroupRole(dto.ownerRole());
        group.addMember(ownerMember);

        // 6. save (the cascade saves the member too)
        GameGroup saved = gameGroupRepository.save(group);

        // 7. return the DTO
        return gameGroupMapper.toReadOnlyDTO(saved);
    }

    @Transactional(readOnly = true)
    public GameGroupReadOnlyDTO getByUuid(UUID uuid) {
        GameGroup group = gameGroupRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Game group not found"));
        return gameGroupMapper.toReadOnlyDTO(group);
    }
}
