package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.Invite;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InviteRepository extends JpaRepository<Invite, Long> {

    Optional<Invite> findByUuid(UUID uuid);

    boolean existsByUserAndGameGroupAndInviteStatus(
            User user, GameGroup gameGroup, RequestStatus status);

    @EntityGraph(attributePaths = {"user", "gameGroup"})
    List<Invite> findByUserAndInviteStatusOrderByCreatedAtAsc(
            User user, RequestStatus status);

    void deleteByGameGroup(GameGroup gameGroup);
}