package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.GameGroupInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.GameGroupReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.GameGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import gr.aueb.cf.ttrpgfinder.dto.OwnershipTransferDTO;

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

    @DeleteMapping("/{uuid}/members/{userUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable UUID uuid,
                             @PathVariable UUID userUuid,
                             @RequestParam UUID requesterUuid) {
        gameGroupService.removeMember(uuid, userUuid, requesterUuid);
    }

    @PutMapping("/{uuid}/owner")
    public GameGroupReadOnlyDTO transferOwnership(@PathVariable UUID uuid,
                                                  @RequestParam UUID ownerUuid,
                                                  @Valid @RequestBody OwnershipTransferDTO dto) {
        return gameGroupService.transferOwnership(uuid, ownerUuid, dto);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID uuid,
                       @RequestParam UUID ownerUuid) {
        gameGroupService.delete(uuid, ownerUuid);
    }
}
