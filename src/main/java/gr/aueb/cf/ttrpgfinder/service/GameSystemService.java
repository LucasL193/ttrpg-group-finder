package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.GameSystemInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameSystemReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.mapper.GameSystemMapper;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import gr.aueb.cf.ttrpgfinder.repository.GameSystemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameSystemService {

    private final GameSystemRepository gameSystemRepository;
    private final GameSystemMapper gameSystemMapper;

    @Transactional
    public GameSystemReadOnlyDTO create(GameSystemInsertDTO dto) {
        GameSystem gameSystem = gameSystemMapper.toEntity(dto);

        if (gameSystemRepository.existsByName(gameSystem.getName())) {
            throw new EntityAlreadyExistsException(
                    "Game system '" + gameSystem.getName() + "' already exists");

        }

        GameSystem saved = gameSystemRepository.save(gameSystem);
        return gameSystemMapper.toReadOnlyDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<GameSystemReadOnlyDTO> getAll() {
        return gameSystemRepository.findAll().stream()
                .map(gameSystemMapper::toReadOnlyDTO)
                .toList();
    }
}
