package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.exception.BusinessRuleException;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.repository.GroupMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GroupMembershipService {

    private final GroupMemberRepository groupMemberRepository;

    public void checkCanJoin(User user, GameGroup group, GroupRole role) {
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

    public void addMember(User user, GameGroup group, GroupRole role) {
        checkCanJoin(user, group, role);

        GroupMember member = new GroupMember();
        member.setUser(user);
        member.setGroupRole(role);
        group.addMember(member);
    }
}
