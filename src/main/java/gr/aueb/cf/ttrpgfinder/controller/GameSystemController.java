package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.GameSystemInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameSystemReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.GameSystemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game-systems")
@RequiredArgsConstructor
public class GameSystemController {

    private final GameSystemService gameSystemService;

    @GetMapping
    public List<GameSystemReadOnlyDTO> getAll() {
        return gameSystemService.getAll();
    }

    @PostMapping
    public ResponseEntity<GameSystemReadOnlyDTO> create(@Valid @RequestBody GameSystemInsertDTO dto) {
        GameSystemReadOnlyDTO created = gameSystemService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
