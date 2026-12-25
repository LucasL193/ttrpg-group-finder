package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface GameGroupRepository extends JpaRepository<GameGroup, Long>,
        JpaSpecificationExecutor<GameGroup> {

    Optional<GameGroup> findByUuid(UUID uuid);

    @Override
    @EntityGraph(attributePaths = {"owner", "gameSystem"})
    Page<GameGroup> findAll(Specification<GameGroup> spec, Pageable pageable);
}