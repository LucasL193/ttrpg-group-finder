package gr.aueb.cf.ttrpgfinder.repository;

import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameSystemRepository extends JpaRepository<GameSystem, Long> {

    boolean existsByName(String name);
}
