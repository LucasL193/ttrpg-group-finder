package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.GameGroupInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameGroupReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.dto.OwnershipTransferDTO;
import gr.aueb.cf.ttrpgfinder.exception.BusinessRuleException;
import gr.aueb.cf.ttrpgfinder.exception.ForbiddenActionException;
import gr.aueb.cf.ttrpgfinder.exception.InvalidInputException;
import gr.aueb.cf.ttrpgfinder.exception.ResourceNotFoundException;
import gr.aueb.cf.ttrpgfinder.mapper.GameGroupMapper;
import gr.aueb.cf.ttrpgfinder.model.Capability;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;
import gr.aueb.cf.ttrpgfinder.model.Role;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import gr.aueb.cf.ttrpgfinder.repository.GameGroupRepository;
import gr.aueb.cf.ttrpgfinder.repository.GameSystemRepository;
import gr.aueb.cf.ttrpgfinder.repository.InviteRepository;
import gr.aueb.cf.ttrpgfinder.repository.JoinRequestRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameGroupServiceTest {

    @Mock private GameGroupRepository gameGroupRepository;
    @Mock private UserRepository userRepository;
    @Mock private GameSystemRepository gameSystemRepository;
    @Mock private JoinRequestRepository joinRequestRepository;
    @Mock private InviteRepository inviteRepository;

    @Spy private GameGroupMapper gameGroupMapper = new GameGroupMapper();

    @InjectMocks private GameGroupService gameGroupService;

    private final User owner = createUser(1L, "owner");
    private final User player = createUser(2L, "player");
    private final User stranger = createUser(3L, "stranger");

    // ---------- create ----------

    @Test
    void create_savesGroupWithOwnerAsMember_whenRequestValid() {
        GameSystem system = new GameSystem();
        system.setId(1L);
        system.setName("D&D 5e");
        givenUser(owner);
        when(gameSystemRepository.findById(1L)).thenReturn(Optional.of(system));
        when(gameGroupRepository.save(any(GameGroup.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        GameGroupReadOnlyDTO result = gameGroupService.create(
                owner.getUuid(), insertDTO("Europe/Athens", SessionMode.ONLINE, null));

        assertThat(result.ownerUuid()).isEqualTo(owner.getUuid());
        assertThat(result.members())
                .singleElement()
                .satisfies(member -> {
                    assertThat(member.userUuid()).isEqualTo(owner.getUuid());
                    assertThat(member.groupRole()).isEqualTo(GroupRole.GM);
                });
    }

    @Test
    void create_throwsInvalidInput_whenTimezoneUnknown() {
        assertThatThrownBy(() -> gameGroupService.create(
                owner.getUuid(), insertDTO("Mars/Olympus", SessionMode.ONLINE, null)))
                .isInstanceOf(InvalidInputException.class);
        verifyNoInteractions(gameGroupRepository);
    }

    @Test
    void create_throwsInvalidInput_whenInPersonWithoutLocation() {
        assertThatThrownBy(() -> gameGroupService.create(
                owner.getUuid(), insertDTO("Europe/Athens", SessionMode.IN_PERSON, " ")))
                .isInstanceOf(InvalidInputException.class);
        verifyNoInteractions(gameGroupRepository);
    }

    @Test
    void create_throwsNotFound_whenGameSystemDoesNotExist() {
        givenUser(owner);
        when(gameSystemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameGroupService.create(
                owner.getUuid(), insertDTO("Europe/Athens", SessionMode.ONLINE, null)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(gameGroupRepository);
    }

    // ---------- removeMember ----------

    @Test
    void removeMember_removesMember_whenMemberLeaves() {
        GameGroup group = givenGroup(owner, player);
        givenUser(player);

        gameGroupService.removeMember(group.getUuid(), player.getUuid(), player.getUuid());

        assertThat(group.findMember(player)).isEmpty();
        assertThat(group.getMembers()).hasSize(1);
    }

    @Test
    void removeMember_removesMember_whenOwnerKicks() {
        GameGroup group = givenGroup(owner, player);
        givenUser(owner);
        givenUser(player);

        gameGroupService.removeMember(group.getUuid(), player.getUuid(), owner.getUuid());

        assertThat(group.findMember(player)).isEmpty();
    }

    @Test
    void removeMember_throwsForbidden_whenRequesterIsNotOwner() {
        GameGroup group = givenGroup(owner, player);
        givenUser(player);
        givenUser(stranger);

        assertThatThrownBy(() -> gameGroupService.removeMember(
                group.getUuid(), player.getUuid(), stranger.getUuid()))
                .isInstanceOf(ForbiddenActionException.class);
        assertThat(group.getMembers()).hasSize(2);
    }

    @Test
    void removeMember_throwsNotFound_whenUserIsNotMember() {
        GameGroup group = givenGroup(owner);
        givenUser(stranger);

        assertThatThrownBy(() -> gameGroupService.removeMember(
                group.getUuid(), stranger.getUuid(), stranger.getUuid()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeMember_throwsBusinessRule_whenOwnerLeavesWithOtherMembers() {
        GameGroup group = givenGroup(owner, player);
        givenUser(owner);

        assertThatThrownBy(() -> gameGroupService.removeMember(
                group.getUuid(), owner.getUuid(), owner.getUuid()))
                .isInstanceOf(BusinessRuleException.class);
        assertThat(group.getMembers()).hasSize(2);
        verify(gameGroupRepository, never()).delete(any(GameGroup.class));
    }

    @Test
    void removeMember_deletesGroup_whenOwnerIsOnlyMember() {
        GameGroup group = givenGroup(owner);
        givenUser(owner);

        gameGroupService.removeMember(group.getUuid(), owner.getUuid(), owner.getUuid());

        verifyGroupDeleted(group);
    }

    // ---------- transferOwnership ----------

    @Test
    void transferOwnership_changesOwner_whenNewOwnerIsMember() {
        GameGroup group = givenGroup(owner, player);
        givenUser(owner);
        givenUser(player);

        GameGroupReadOnlyDTO result = gameGroupService.transferOwnership(
                group.getUuid(), owner.getUuid(), new OwnershipTransferDTO(player.getUuid()));

        assertThat(group.getOwner()).isSameAs(player);
        assertThat(result.ownerUuid()).isEqualTo(player.getUuid());
    }

    @Test
    void transferOwnership_throwsBusinessRule_whenNewOwnerIsAlreadyOwner() {
        GameGroup group = givenGroup(owner);
        givenUser(owner);

        assertThatThrownBy(() -> gameGroupService.transferOwnership(
                group.getUuid(), owner.getUuid(), new OwnershipTransferDTO(owner.getUuid())))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("This user is already the owner");
    }

    @Test
    void transferOwnership_throwsBusinessRule_whenNewOwnerIsNotMember() {
        GameGroup group = givenGroup(owner);
        givenUser(owner);
        givenUser(stranger);

        assertThatThrownBy(() -> gameGroupService.transferOwnership(
                group.getUuid(), owner.getUuid(), new OwnershipTransferDTO(stranger.getUuid())))
                .isInstanceOf(BusinessRuleException.class);
        assertThat(group.getOwner()).isSameAs(owner);
    }

    @Test
    void transferOwnership_throwsForbidden_whenRequesterIsNotOwner() {
        GameGroup group = givenGroup(owner, player);
        givenUser(player);

        assertThatThrownBy(() -> gameGroupService.transferOwnership(
                group.getUuid(), player.getUuid(), new OwnershipTransferDTO(player.getUuid())))
                .isInstanceOf(ForbiddenActionException.class);
        assertThat(group.getOwner()).isSameAs(owner);
    }

    // ---------- delete ----------

    @Test
    void delete_deletesGroup_whenUserIsOwner() {
        GameGroup group = givenGroup(owner);
        giveRole(owner, "USER");

        gameGroupService.delete(group.getUuid(), owner);

        verifyGroupDeleted(group);
    }

    @Test
    void delete_deletesGroup_whenUserCanDeleteAnyGroup() {
        GameGroup group = givenGroup(owner);
        giveRole(stranger, "ADMIN", "DELETE_ANY_GROUP");

        gameGroupService.delete(group.getUuid(), stranger);

        verifyGroupDeleted(group);
    }

    @Test
    void delete_throwsForbidden_whenUserIsNeitherOwnerNorAdmin() {
        GameGroup group = givenGroup(owner);
        giveRole(stranger, "USER");

        assertThatThrownBy(() -> gameGroupService.delete(group.getUuid(), stranger))
                .isInstanceOf(ForbiddenActionException.class);
        verify(gameGroupRepository, never()).delete(any(GameGroup.class));
    }

    // ---------- βοηθητικές μέθοδοι ----------

    private void givenUser(User user) {
        when(userRepository.findByUuid(user.getUuid())).thenReturn(Optional.of(user));
    }

    // Ο πρώτος user είναι owner και GM, οι υπόλοιποι players
    private GameGroup givenGroup(User groupOwner, User... players) {
        GameGroup group = new GameGroup();
        group.setOwner(groupOwner);
        group.setTimezone(ZoneId.of("Europe/Athens"));
        group.setGameSystem(new GameSystem());
        addMember(group, groupOwner, GroupRole.GM);
        for (User player : players) {
            addMember(group, player, GroupRole.PLAYER);
        }
        when(gameGroupRepository.findByUuid(group.getUuid())).thenReturn(Optional.of(group));
        return group;
    }

    private void addMember(GameGroup group, User user, GroupRole role) {
        GroupMember member = new GroupMember();
        member.setUser(user);
        member.setGroupRole(role);
        // Το createdAt το βάζει κανονικά η βάση· ο mapper ταξινομεί με αυτό
        ReflectionTestUtils.setField(member, "createdAt", Instant.now());
        group.addMember(member);
    }

    private void giveRole(User user, String roleName, String... capabilityNames) {
        Role role = new Role();
        ReflectionTestUtils.setField(role, "name", roleName);
        for (String name : capabilityNames) {
            Capability capability = new Capability();
            ReflectionTestUtils.setField(capability, "name", name);
            role.getCapabilities().add(capability);
        }
        user.setRole(role);
    }

    private void verifyGroupDeleted(GameGroup group) {
        verify(joinRequestRepository).deleteByGameGroup(group);
        verify(inviteRepository).deleteByGameGroup(group);
        verify(gameGroupRepository).delete(group);
    }

    private GameGroupInsertDTO insertDTO(String timezone, SessionMode mode, String location) {
        return new GameGroupInsertDTO(
                "Test group", 5, null, LocalTime.of(20, 0), timezone,
                Set.of(DayOfWeek.FRIDAY), GameFrequency.values()[0], mode, location,
                1L, GroupRole.GM);
    }

    private static User createUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }
}
