package gr.aueb.cf.ttrpgfinder.mapper;

import gr.aueb.cf.ttrpgfinder.dto.JoinRequestInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.JoinRequestReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.JoinRequest;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.stereotype.Component;

@Component
public class JoinRequestMapper {

    public JoinRequest toEntity(JoinRequestInsertDTO dto, User user, GameGroup gameGroup) {
        JoinRequest joinRequest = new JoinRequest();
        joinRequest.setUser(user);
        joinRequest.setGameGroup(gameGroup);
        joinRequest.setRequestedRole(dto.requestedRole());
        return joinRequest;
    }

    public JoinRequestReadOnlyDTO toReadOnlyDTO(JoinRequest joinRequest) {
        return new JoinRequestReadOnlyDTO(
                joinRequest.getUuid(),
                joinRequest.getUser().getUuid(),
                joinRequest.getUser().getUsername(),
                joinRequest.getGameGroup().getUuid(),
                joinRequest.getRequestedRole(),
                joinRequest.getJoinRequestStatus(),
                joinRequest.getCreatedAt()
        );
    }
}