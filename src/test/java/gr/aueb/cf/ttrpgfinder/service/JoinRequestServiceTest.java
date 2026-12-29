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
import gr.aueb.cf.ttrpgfinder.repository.InviteRepository;
import gr.aueb.cf.ttrpgfinder.repository.JoinRequestRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JoinRequestServiceTest {

    @Mock private JoinRequestRepository joinRequestRepository;
    @Mock private InviteRepository inviteRepository;
    @Mock private GameGroupRepository gameGroupRepository;
    @Mock private UserRepository userRepository;
    @Mock private GroupMembershipService groupMembershipService;

    @Spy private JoinRequestMapper joinRequestMapper = new JoinRequestMapper();

    @InjectMocks private JoinRequestService joinRequestService;

    private final User owner = createUser(1L, "owner");
    private final User applicant = createUser(2L, "applicant");
    private final GameGroup group = createGroup(owner);

    // ---------- create ----------

    @Test
    void create_savesPendingRequest_whenAllChecksPass() {
        givenGroupAndApplicant();
        when(joinRequestRepository.save(any(JoinRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JoinRequestReadOnlyDTO result =
                joinRequestService.create(group.getUuid(), applicant.getUuid(), insertDTO());

        assertThat(result.userUuid()).isEqualTo(applicant.getUuid());
        assertThat(result.requestedRole()).isEqualTo(GroupRole.PLAYER);
        assertThat(result.status()).isEqualTo(RequestStatus.PENDING);
        verify(groupMembershipService).checkCanJoin(applicant, group, GroupRole.PLAYER);
    }

    @Test
    void create_throwsNotFound_whenGroupDoesNotExist() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                joinRequestService.create(group.getUuid(), applicant.getUuid(), insertDTO()))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(joinRequestRepository);
    }

    @Test
    void create_throwsAlreadyExists_whenPendingRequestExists() {
        givenGroupAndApplicant();
        when(joinRequestRepository.existsByUserAndGameGroupAndJoinRequestStatus(
                applicant, group, RequestStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() ->
                joinRequestService.create(group.getUuid(), applicant.getUuid(), insertDTO()))
                .isInstanceOf(EntityAlreadyExistsException.class);
        verify(joinRequestRepository, never()).save(any());
    }

    @Test
    void create_throwsBusinessRule_whenPendingInviteExists() {
        givenGroupAndApplicant();
        when(inviteRepository.existsByUserAndGameGroupAndInviteStatus(
                applicant, group, RequestStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() ->
                joinRequestService.create(group.getUuid(), applicant.getUuid(), insertDTO()))
                .isInstanceOf(BusinessRuleException.class);
        verify(joinRequestRepository, never()).save(any());
    }

    @Test
    void create_doesNotSave_whenUserCannotJoin() {
        givenGroupAndApplicant();
        doThrow(new BusinessRuleException("The group is full"))
                .when(groupMembershipService).checkCanJoin(applicant, group, GroupRole.PLAYER);

        assertThatThrownBy(() ->
                joinRequestService.create(group.getUuid(), applicant.getUuid(), insertDTO()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("The group is full");
        verify(joinRequestRepository, never()).save(any());
    }

    // ---------- getPending ----------

    @Test
    void getPending_returnsRequests_whenRequesterIsOwner() {
        givenGroupAndOwner();
        JoinRequest request = joinRequestMapper.toEntity(insertDTO(), applicant, group);
        when(joinRequestRepository.findByGameGroupAndJoinRequestStatusOrderByCreatedAtAsc(
                group, RequestStatus.PENDING)).thenReturn(List.of(request));

        List<JoinRequestReadOnlyDTO> result =
                joinRequestService.getPending(group.getUuid(), owner.getUuid());

        assertThat(result)
                .singleElement()
                .satisfies(dto -> assertThat(dto.uuid()).isEqualTo(request.getUuid()));
    }

    @Test
    void getPending_throwsForbidden_whenRequesterIsNotOwner() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.of(group));
        when(userRepository.findByUuid(applicant.getUuid())).thenReturn(Optional.of(applicant));

        assertThatThrownBy(() ->
                joinRequestService.getPending(group.getUuid(), applicant.getUuid()))
                .isInstanceOf(ForbiddenActionException.class);
        verifyNoInteractions(joinRequestRepository);
    }

    // ---------- accept / reject ----------

    @Test
    void accept_addsMemberAndMarksAccepted_whenRequestIsPending() {
        JoinRequest request = givenRequest();
        givenOwner();

        JoinRequestReadOnlyDTO result =
                joinRequestService.accept(request.getUuid(), owner.getUuid());

        assertThat(result.status()).isEqualTo(RequestStatus.ACCEPTED);
        verify(groupMembershipService).addMember(applicant, group, GroupRole.PLAYER);
    }

    @Test
    void accept_throwsForbidden_whenRequesterIsNotOwner() {
        JoinRequest request = givenRequest();
        when(userRepository.findByUuid(applicant.getUuid())).thenReturn(Optional.of(applicant));

        assertThatThrownBy(() ->
                joinRequestService.accept(request.getUuid(), applicant.getUuid()))
                .isInstanceOf(ForbiddenActionException.class);
        verifyNoInteractions(groupMembershipService);
    }

    @Test
    void accept_throwsBusinessRule_whenRequestAlreadyAnswered() {
        JoinRequest request = givenRequest();
        givenOwner();
        request.setJoinRequestStatus(RequestStatus.ACCEPTED);

        assertThatThrownBy(() ->
                joinRequestService.accept(request.getUuid(), owner.getUuid()))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(groupMembershipService);
    }

    @Test
    void accept_throwsNotFound_whenRequestDoesNotExist() {
        UUID unknown = UUID.randomUUID();
        when(joinRequestRepository.findByUuid(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> joinRequestService.accept(unknown, owner.getUuid()))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(groupMembershipService);
    }

    @Test
    void reject_marksRejectedWithoutAddingMember_whenRequestIsPending() {
        JoinRequest request = givenRequest();
        givenOwner();

        JoinRequestReadOnlyDTO result =
                joinRequestService.reject(request.getUuid(), owner.getUuid());

        assertThat(result.status()).isEqualTo(RequestStatus.REJECTED);
        verifyNoInteractions(groupMembershipService);
    }

    // ---------- βοηθητικές μέθοδοι ----------

    private void givenGroupAndApplicant() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.of(group));
        when(userRepository.findByUuid(applicant.getUuid())).thenReturn(Optional.of(applicant));
    }

    private void givenGroupAndOwner() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.of(group));
        givenOwner();
    }

    private void givenOwner() {
        when(userRepository.findByUuid(owner.getUuid())).thenReturn(Optional.of(owner));
    }

    private JoinRequest givenRequest() {
        JoinRequest request = joinRequestMapper.toEntity(insertDTO(), applicant, group);
        when(joinRequestRepository.findByUuid(request.getUuid())).thenReturn(Optional.of(request));
        return request;
    }

    private JoinRequestInsertDTO insertDTO() {
        return new JoinRequestInsertDTO(GroupRole.PLAYER);
    }

    private static User createUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    private static GameGroup createGroup(User owner) {
        GameGroup group = new GameGroup();
        group.setGroupName("Test group");
        group.setOwner(owner);
        return group;
    }
}