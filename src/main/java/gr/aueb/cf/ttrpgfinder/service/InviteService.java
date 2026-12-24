package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.InviteInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.InviteReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.exception.BusinessRuleException;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.exception.ForbiddenActionException;
import gr.aueb.cf.ttrpgfinder.exception.ResourceNotFoundException;
import gr.aueb.cf.ttrpgfinder.mapper.InviteMapper;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.Invite;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;
import gr.aueb.cf.ttrpgfinder.repository.GameGroupRepository;
import gr.aueb.cf.ttrpgfinder.repository.InviteRepository;
import gr.aueb.cf.ttrpgfinder.repository.JoinRequestRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InviteService {

    private final InviteRepository inviteRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final GameGroupRepository gameGroupRepository;
    private final UserRepository userRepository;
    private final GroupMembershipService groupMembershipService;
    private final InviteMapper inviteMapper;

    @Transactional
    public InviteReadOnlyDTO create(UUID groupUuid, UUID ownerUuid, InviteInsertDTO dto) {
        GameGroup group = gameGroupRepository.findByUuid(groupUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Game group not found"));
        if (!group.isOwnedBy(findUser(ownerUuid))) {
            throw new ForbiddenActionException("Only the owner can send invites");
        }
        User user = findUser(dto.userUuid());

        if (inviteRepository.existsByUserAndGameGroupAndInviteStatus(
                user, group, RequestStatus.PENDING)) {
            throw new EntityAlreadyExistsException("There is already a pending invite for this user");
        }
        if (joinRequestRepository.existsByUserAndGameGroupAndJoinRequestStatus(
                user, group, RequestStatus.PENDING)) {
            throw new BusinessRuleException(
                    "This user has already asked to join, accept the join request instead");
        }
        groupMembershipService.checkCanJoin(user, group, dto.offeredRole());

        Invite saved = inviteRepository.save(inviteMapper.toEntity(dto, user, group));
        return inviteMapper.toReadOnlyDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<InviteReadOnlyDTO> getPending(UUID userUuid) {
        return inviteRepository
                .findByUserAndInviteStatusOrderByCreatedAtAsc(findUser(userUuid), RequestStatus.PENDING)
                .stream()
                .map(inviteMapper::toReadOnlyDTO)
                .toList();
    }

    @Transactional
    public InviteReadOnlyDTO accept(UUID inviteUuid, UUID userUuid) {
        Invite invite = findPendingForInvitee(inviteUuid, userUuid);
        groupMembershipService.addMember(
                invite.getUser(), invite.getGameGroup(), invite.getOfferedRole());
        invite.setInviteStatus(RequestStatus.ACCEPTED);
        return inviteMapper.toReadOnlyDTO(invite);
    }

    @Transactional
    public InviteReadOnlyDTO reject(UUID inviteUuid, UUID userUuid) {
        Invite invite = findPendingForInvitee(inviteUuid, userUuid);
        invite.setInviteStatus(RequestStatus.REJECTED);
        return inviteMapper.toReadOnlyDTO(invite);
    }

    private Invite findPendingForInvitee(UUID inviteUuid, UUID userUuid) {
        Invite invite = inviteRepository.findByUuid(inviteUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Invite not found"));
        if (!invite.getUser().getUuid().equals(userUuid)) {
            throw new ForbiddenActionException("Only the invited user can answer this invite");
        }
        if (!invite.isPending()) {
            throw new BusinessRuleException("The invite has already been answered");
        }
        return invite;
    }

    private User findUser(UUID uuid) {
        return userRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
