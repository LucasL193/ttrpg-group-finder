package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.JoinRequest;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {

    Optional<JoinRequest> findByUuid(UUID uuid);

    boolean existsByUserAndGameGroupAndJoinRequestStatus(
            User user, GameGroup gameGroup, RequestStatus status);

    @EntityGraph(attributePaths = "user")
    List<JoinRequest> findByGameGroupAndJoinRequestStatusOrderByCreatedAtAsc(
            GameGroup gameGroup, RequestStatus status);

    void deleteByGameGroup(GameGroup gameGroup);
}
