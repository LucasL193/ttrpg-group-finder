package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.LfgPost;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface LfgPostRepository extends JpaRepository<LfgPost, Long>,
        JpaSpecificationExecutor<LfgPost> {

    Optional<LfgPost> findByUuid(UUID uuid);

    boolean existsByUser(User user);

    @Override
    @EntityGraph(attributePaths = {"user"})
    Page<LfgPost> findAll(Specification<LfgPost> spec, Pageable pageable);
}