package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.LfgPost;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LfgPostRepository extends JpaRepository<LfgPost, Long> {

    Optional<LfgPost> findByUuid(UUID uuid);

    boolean existsByUser(User user);
}