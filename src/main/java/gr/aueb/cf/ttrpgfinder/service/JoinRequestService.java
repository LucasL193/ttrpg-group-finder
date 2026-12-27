package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.JoinRequestInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.JoinRequestReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.exception.BusinessRuleException;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.exception.ForbiddenActionException;
import gr.aueb.cf.ttrpgfinder.exception.ResourceNotFoundException;
import gr.aueb.cf.ttrpgfinder.mapper.JoinRequestMapper;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.JoinRequest;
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
public class JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final InviteRepository inviteRepository;
    private final GameGroupRepository gameGroupRepository;
    private final UserRepository userRepository;
    private final GroupMembershipService groupMembershipService;
    private final JoinRequestMapper joinRequestMapper;

    @Transactional
    public JoinRequestReadOnlyDTO create(UUID groupUuid, UUID userUuid, JoinRequestInsertDTO dto) {
        GameGroup group = findGroup(groupUuid);
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (joinRequestRepository.existsByUserAndGameGroupAndJoinRequestStatus(
                user, group, RequestStatus.PENDING)) {
            throw new EntityAlreadyExistsException("There is already a pending request for this group");
        }
        if (inviteRepository.existsByUserAndGameGroupAndInviteStatus(
                user, group, RequestStatus.PENDING)) {
            throw new BusinessRuleException(
                    "You already have an invite for this group, accept it instead");
        }
        groupMembershipService.checkCanJoin(user, group, dto.requestedRole());

        JoinRequest saved = joinRequestRepository.save(
                joinRequestMapper.toEntity(dto, user, group));
        return joinRequestMapper.toReadOnlyDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<JoinRequestReadOnlyDTO> getPending(UUID groupUuid, UUID ownerUuid) {
        GameGroup group = findGroup(groupUuid);
        checkOwner(group, ownerUuid);

        return joinRequestRepository
                .findByGameGroupAndJoinRequestStatusOrderByCreatedAtAsc(group, RequestStatus.PENDING)
                .stream()
                .map(joinRequestMapper::toReadOnlyDTO)
                .toList();
    }

    @Transactional
    public JoinRequestReadOnlyDTO accept(UUID requestUuid, UUID ownerUuid) {
        JoinRequest request = findPendingForOwner(requestUuid, ownerUuid);
        groupMembershipService.addMember(
                request.getUser(), request.getGameGroup(), request.getRequestedRole());
        request.setJoinRequestStatus(RequestStatus.ACCEPTED);
        return joinRequestMapper.toReadOnlyDTO(request);
    }

    @Transactional
    public JoinRequestReadOnlyDTO reject(UUID requestUuid, UUID ownerUuid) {
        JoinRequest request = findPendingForOwner(requestUuid, ownerUuid);
        request.setJoinRequestStatus(RequestStatus.REJECTED);
        return joinRequestMapper.toReadOnlyDTO(request);
    }

    private JoinRequest findPendingForOwner(UUID requestUuid, UUID ownerUuid) {
        JoinRequest request = joinRequestRepository.findByUuid(requestUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Join request not found"));
        checkOwner(request.getGameGroup(), ownerUuid);
        if (!request.isPending()) {
            throw new BusinessRuleException("The request has already been answered");
        }
        return request;
    }

    private GameGroup findGroup(UUID groupUuid) {
        return gameGroupRepository.findByUuid(groupUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Game group not found"));
    }

    private void checkOwner(GameGroup group, UUID ownerUuid) {
        User owner = userRepository.findByUuid(ownerUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!group.isOwnedBy(owner)) {
            throw new ForbiddenActionException("Only the owner can manage join requests");
        }
    }
}
