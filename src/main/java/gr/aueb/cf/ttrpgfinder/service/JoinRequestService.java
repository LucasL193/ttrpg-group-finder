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
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;
import gr.aueb.cf.ttrpgfinder.repository.GameGroupRepository;
import gr.aueb.cf.ttrpgfinder.repository.GroupMemberRepository;
import gr.aueb.cf.ttrpgfinder.repository.JoinRequestRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final GameGroupRepository gameGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final JoinRequestMapper joinRequestMapper;

    @Transactional
    public JoinRequestReadOnlyDTO create(UUID groupUuid, JoinRequestInsertDTO dto) {
        GameGroup group = findGroup(groupUuid);
        User user = userRepository.findByUuid(dto.userUuid())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (joinRequestRepository.existsByUserAndGameGroupAndJoinRequestStatus(
                user, group, RequestStatus.PENDING)) {
            throw new EntityAlreadyExistsException("There is already a pending request for this group");
        }
        checkCanJoin(user, group, dto.requestedRole());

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
        GameGroup group = request.getGameGroup();
        User user = request.getUser();

        checkCanJoin(user, group, request.getRequestedRole());

        GroupMember member = new GroupMember();
        member.setUser(user);
        member.setGroupRole(request.getRequestedRole());
        group.addMember(member);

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

    private void checkCanJoin(User user, GameGroup group, GroupRole role) {
        if (groupMemberRepository.existsByUserAndGameGroup(user, group)) {
            throw new EntityAlreadyExistsException("User is already a member of this group");
        }
        if (group.isFull()) {
            throw new BusinessRuleException("The group is full");
        }
        if (role == GroupRole.GM && group.hasGm()) {
            throw new BusinessRuleException("The group already has a GM");
        }
    }
}
