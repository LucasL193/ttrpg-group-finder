package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GameGroupRepository extends JpaRepository<GameGroup, Long> {

    Optional<GameGroup> findByUuid(UUID uuid);
}
