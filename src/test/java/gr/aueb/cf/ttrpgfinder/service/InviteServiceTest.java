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
class InviteServiceTest {

    // Ψεύτικοι συνεργάτες του service
    @Mock private InviteRepository inviteRepository;
    @Mock private JoinRequestRepository joinRequestRepository;
    @Mock private GameGroupRepository gameGroupRepository;
    @Mock private UserRepository userRepository;
    @Mock private GroupMembershipService groupMembershipService;

    // Πραγματικός mapper: δεν μιλάει με βάση
    @Spy private InviteMapper inviteMapper = new InviteMapper();

    @InjectMocks private InviteService inviteService;

    private final User owner = createUser(1L, "owner");
    private final User invitee = createUser(2L, "invitee");
    private final GameGroup group = createGroup(owner);

    // ---------- create ----------

    @Test
    void create_savesPendingInvite_whenAllChecksPass() {
        givenGroupAndUsers();
        when(inviteRepository.save(any(Invite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InviteReadOnlyDTO result = inviteService.create(group.getUuid(), owner.getUuid(), insertDTO());

        assertThat(result.userUuid()).isEqualTo(invitee.getUuid());
        assertThat(result.offeredRole()).isEqualTo(GroupRole.PLAYER);
        assertThat(result.status()).isEqualTo(RequestStatus.PENDING);
        verify(groupMembershipService).checkCanJoin(invitee, group, GroupRole.PLAYER);
    }

    @Test
    void create_throwsNotFound_whenGroupDoesNotExist() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inviteService.create(group.getUuid(), owner.getUuid(), insertDTO()))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(inviteRepository);
    }

    @Test
    void create_throwsForbidden_whenRequesterIsNotOwner() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.of(group));
        when(userRepository.findByUuid(invitee.getUuid())).thenReturn(Optional.of(invitee));

        assertThatThrownBy(() -> inviteService.create(group.getUuid(), invitee.getUuid(), insertDTO()))
                .isInstanceOf(ForbiddenActionException.class);
        verify(inviteRepository, never()).save(any());
    }

    @Test
    void create_throwsAlreadyExists_whenPendingInviteExists() {
        givenGroupAndUsers();
        when(inviteRepository.existsByUserAndGameGroupAndInviteStatus(
                invitee, group, RequestStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() -> inviteService.create(group.getUuid(), owner.getUuid(), insertDTO()))
                .isInstanceOf(EntityAlreadyExistsException.class);
        verify(inviteRepository, never()).save(any());
    }

    @Test
    void create_throwsBusinessRule_whenPendingJoinRequestExists() {
        givenGroupAndUsers();
        when(joinRequestRepository.existsByUserAndGameGroupAndJoinRequestStatus(
                invitee, group, RequestStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() -> inviteService.create(group.getUuid(), owner.getUuid(), insertDTO()))
                .isInstanceOf(BusinessRuleException.class);
        verify(inviteRepository, never()).save(any());
    }

    @Test
    void create_doesNotSave_whenUserCannotJoin() {
        givenGroupAndUsers();
        doThrow(new BusinessRuleException("The group is full"))
                .when(groupMembershipService).checkCanJoin(invitee, group, GroupRole.PLAYER);

        assertThatThrownBy(() -> inviteService.create(group.getUuid(), owner.getUuid(), insertDTO()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("The group is full");
        verify(inviteRepository, never()).save(any());
    }

    // ---------- accept / reject ----------

    @Test
    void accept_addsMemberAndMarksAccepted_whenInviteIsPending() {
        Invite invite = givenInvite();

        InviteReadOnlyDTO result = inviteService.accept(invite.getUuid(), invitee.getUuid());

        assertThat(result.status()).isEqualTo(RequestStatus.ACCEPTED);
        verify(groupMembershipService).addMember(invitee, group, GroupRole.PLAYER);
    }

    @Test
    void accept_throwsForbidden_whenUserIsNotTheInvitee() {
        Invite invite = givenInvite();

        assertThatThrownBy(() -> inviteService.accept(invite.getUuid(), owner.getUuid()))
                .isInstanceOf(ForbiddenActionException.class);
        verifyNoInteractions(groupMembershipService);
    }

    @Test
    void accept_throwsBusinessRule_whenInviteAlreadyAnswered() {
        Invite invite = givenInvite();
        invite.setInviteStatus(RequestStatus.REJECTED);

        assertThatThrownBy(() -> inviteService.accept(invite.getUuid(), invitee.getUuid()))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(groupMembershipService);
    }

    @Test
    void reject_marksRejectedWithoutAddingMember_whenInviteIsPending() {
        Invite invite = givenInvite();

        InviteReadOnlyDTO result = inviteService.reject(invite.getUuid(), invitee.getUuid());

        assertThat(result.status()).isEqualTo(RequestStatus.REJECTED);
        verifyNoInteractions(groupMembershipService);
    }

    // ---------- βοηθητικές μέθοδοι ----------

    private void givenGroupAndUsers() {
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.of(group));
        when(userRepository.findByUuid(owner.getUuid())).thenReturn(Optional.of(owner));
        when(userRepository.findByUuid(invitee.getUuid())).thenReturn(Optional.of(invitee));
    }

    private Invite givenInvite() {
        Invite invite = inviteMapper.toEntity(insertDTO(), invitee, group);
        when(inviteRepository.findByUuid(invite.getUuid())).thenReturn(Optional.of(invite));
        return invite;
    }

    private InviteInsertDTO insertDTO() {
        return new InviteInsertDTO(invitee.getUuid(), GroupRole.PLAYER);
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
