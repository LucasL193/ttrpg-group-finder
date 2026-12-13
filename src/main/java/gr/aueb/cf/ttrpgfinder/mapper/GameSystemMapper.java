package gr.aueb.cf.ttrpgfinder.mapper;

import gr.aueb.cf.ttrpgfinder.dto.GameSystemInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameSystemReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import org.springframework.stereotype.Component;

@Component
public class GameSystemMapper {

    public GameSystem toEntity(GameSystemInsertDTO dto) {
        GameSystem gameSystem = new GameSystem();
        gameSystem.setName(dto.name().trim());
        return gameSystem;
    }

    public GameSystemReadOnlyDTO toReadOnlyDTO(GameSystem gameSystem) {
        return new GameSystemReadOnlyDTO(gameSystem.getId(), gameSystem.getName());
    }
}
