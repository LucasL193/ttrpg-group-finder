package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.GameGroupInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameGroupReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.GameGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game-groups")
@RequiredArgsConstructor
public class GameGroupController {

    private final GameGroupService gameGroupService;

    @PostMapping
    public ResponseEntity<GameGroupReadOnlyDTO> create(@Valid @RequestBody GameGroupInsertDTO dto) {
        GameGroupReadOnlyDTO created = gameGroupService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{uuid}")
    public GameGroupReadOnlyDTO getByUuid(@PathVariable UUID uuid) {
        return gameGroupService.getByUuid(uuid);
    }
}
