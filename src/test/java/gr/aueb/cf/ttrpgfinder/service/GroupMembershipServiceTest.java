package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.exception.BusinessRuleException;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.repository.GroupMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupMembershipServiceTest {

    @Mock
    private GroupMemberRepository groupMemberRepository;

    @InjectMocks
    private GroupMembershipService groupMembershipService;

    @Test
    void addMember_addsUserWithRole_whenAllChecksPass() {
        User user = new User();
        GameGroup group = createGroup(4, GroupRole.GM);
        when(groupMemberRepository.existsByUserAndGameGroup(user, group)).thenReturn(false);

        groupMembershipService.addMember(user, group, GroupRole.PLAYER);

        assertThat(group.getMembers())
                .filteredOn(member -> member.getUser() == user)
                .singleElement()
                .satisfies(member -> {
                    assertThat(member.getGroupRole()).isEqualTo(GroupRole.PLAYER);
                    assertThat(member.getGameGroup()).isSameAs(group);
                });
    }

    @Test
    void addMember_addsGm_whenGroupHasNoGm() {
        User user = new User();
        GameGroup group = createGroup(4, GroupRole.PLAYER);
        when(groupMemberRepository.existsByUserAndGameGroup(user, group)).thenReturn(false);

        groupMembershipService.addMember(user, group, GroupRole.GM);

        assertThat(group.hasGm()).isTrue();
        assertThat(group.getMembers()).hasSize(2);
    }

    @Test
    void addMember_throwsAlreadyExists_whenUserIsAlreadyMember() {
        User user = new User();
        GameGroup group = createGroup(4, GroupRole.GM);
        when(groupMemberRepository.existsByUserAndGameGroup(user, group)).thenReturn(true);

        assertThatThrownBy(() -> groupMembershipService.addMember(user, group, GroupRole.PLAYER))
                .isInstanceOf(EntityAlreadyExistsException.class)
                .hasMessage("User is already a member of this group");
        assertThat(group.getMembers()).hasSize(1);
    }

    @Test
    void addMember_throwsBusinessRule_whenGroupIsFull() {
        User user = new User();
        GameGroup group = createGroup(2, GroupRole.GM, GroupRole.PLAYER);
        when(groupMemberRepository.existsByUserAndGameGroup(user, group)).thenReturn(false);

        assertThatThrownBy(() -> groupMembershipService.addMember(user, group, GroupRole.PLAYER))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("The group is full");
        assertThat(group.getMembers()).hasSize(2);
    }

    @Test
    void addMember_throwsBusinessRule_whenGroupAlreadyHasGm() {
        User user = new User();
        GameGroup group = createGroup(4, GroupRole.GM);
        when(groupMemberRepository.existsByUserAndGameGroup(user, group)).thenReturn(false);

        assertThatThrownBy(() -> groupMembershipService.addMember(user, group, GroupRole.GM))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("The group already has a GM");
        assertThat(group.getMembers()).hasSize(1);
    }

    private GameGroup createGroup(int memberLimit, GroupRole... roles) {
        GameGroup group = new GameGroup();
        group.setGroupMemberLimit(memberLimit);
        for (GroupRole role : roles) {
            GroupMember member = new GroupMember();
            member.setUser(new User());
            member.setGroupRole(role);
            group.addMember(member);
        }
        return group;
    }
}
