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
import gr.aueb.cf.ttrpgfinder.dto.OwnershipTransferDTO;
import gr.aueb.cf.ttrpgfinder.exception.BusinessRuleException;
import gr.aueb.cf.ttrpgfinder.exception.ForbiddenActionException;
import gr.aueb.cf.ttrpgfinder.repository.InviteRepository;
import gr.aueb.cf.ttrpgfinder.repository.JoinRequestRepository;
import gr.aueb.cf.ttrpgfinder.specification.GameGroupSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameGroupService {

    private final GameGroupRepository gameGroupRepository;
    private final UserRepository userRepository;
    private final GameSystemRepository gameSystemRepository;
    private final GameGroupMapper gameGroupMapper;
    private final JoinRequestRepository joinRequestRepository;
    private final InviteRepository inviteRepository;

    @Transactional
    public GameGroupReadOnlyDTO create(UUID ownerUuid, GameGroupInsertDTO dto) {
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
        User owner = userRepository.findByUuid(ownerUuid)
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

    @Transactional(readOnly = true)
    public Page<GameGroupReadOnlyDTO> getAll(Long gameSystemId, SessionMode mode,
                                             Boolean hasFreeSlot, Boolean needsGm,
                                             Pageable pageable) {
        Specification<GameGroup> spec = Specification.allOf(
                GameGroupSpecifications.hasGameSystem(gameSystemId),
                GameGroupSpecifications.hasMode(mode),
                GameGroupSpecifications.hasFreeSlot(hasFreeSlot),
                GameGroupSpecifications.needsGm(needsGm));

        return gameGroupRepository.findAll(spec, pageable)
                .map(gameGroupMapper::toReadOnlyDTO);
    }

    @Transactional
    public void removeMember(UUID groupUuid, UUID memberUuid, UUID requesterUuid) {
        GameGroup group = findGroup(groupUuid);
        User requester = findUser(requesterUuid);
        User user = findUser(memberUuid);

        // you can remove yourself, the owner can remove anyone
        if (!requesterUuid.equals(memberUuid) && !group.isOwnedBy(requester)) {
            throw new ForbiddenActionException("Only the owner can remove other members");
        }

        GroupMember member = group.findMember(user)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in this group"));

        if (group.isOwnedBy(user)) {
            if (group.getMembers().size() > 1) {
                throw new BusinessRuleException(
                        "Transfer the ownership or delete the group before leaving");
            }
            // the owner was the only member
            deleteGroup(group);
            return;
        }

        group.removeMember(member);
    }

    @Transactional
    public GameGroupReadOnlyDTO transferOwnership(UUID groupUuid, UUID ownerUuid,
                                                  OwnershipTransferDTO dto) {
        GameGroup group = findGroup(groupUuid);
        checkOwner(group, ownerUuid);
        User newOwner = findUser(dto.newOwnerUuid());

        if (group.isOwnedBy(newOwner)) {
            throw new BusinessRuleException("This user is already the owner");
        }
        if (group.findMember(newOwner).isEmpty()) {
            throw new BusinessRuleException("The new owner must be a member of the group");
        }

        group.setOwner(newOwner);
        return gameGroupMapper.toReadOnlyDTO(group);
    }

    @Transactional
    public void delete(UUID groupUuid, User currentUser) {
        GameGroup group = findGroup(groupUuid);

        boolean canDeleteAny = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("DELETE_ANY_GROUP"));

        if (!canDeleteAny && !group.isOwnedBy(currentUser)) {
            throw new ForbiddenActionException("Only the owner or an admin can delete the group");
        }

        deleteGroup(group);
    }

    private void deleteGroup(GameGroup group) {
        joinRequestRepository.deleteByGameGroup(group);
        inviteRepository.deleteByGameGroup(group);
        gameGroupRepository.delete(group);   // cascade removes the members
    }

    private GameGroup findGroup(UUID groupUuid) {
        return gameGroupRepository.findByUuid(groupUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Game group not found"));
    }

    private User findUser(UUID userUuid) {
        return userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void checkOwner(GameGroup group, UUID ownerUuid) {
        if (!group.isOwnedBy(findUser(ownerUuid))) {
            throw new ForbiddenActionException("Only the owner can manage the group");
        }
    }
}
