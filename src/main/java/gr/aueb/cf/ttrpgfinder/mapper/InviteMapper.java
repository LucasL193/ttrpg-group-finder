package gr.aueb.cf.ttrpgfinder.mapper;

import gr.aueb.cf.ttrpgfinder.dto.InviteInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.InviteReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.Invite;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.stereotype.Component;

@Component
public class InviteMapper {

    public Invite toEntity(InviteInsertDTO dto, User user, GameGroup gameGroup) {
        Invite invite = new Invite();
        invite.setUser(user);
        invite.setGameGroup(gameGroup);
        invite.setOfferedRole(dto.offeredRole());
        return invite;
    }

    public InviteReadOnlyDTO toReadOnlyDTO(Invite invite) {
        return new InviteReadOnlyDTO(
                invite.getUuid(),
                invite.getUser().getUuid(),
                invite.getUser().getUsername(),
                invite.getGameGroup().getUuid(),
                invite.getGameGroup().getGroupName(),
                invite.getOfferedRole(),
                invite.getInviteStatus(),
                invite.getCreatedAt()
        );
    }
}
