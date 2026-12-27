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
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.UUID;

@RestController
@RequestMapping("/api/game-groups")
@RequiredArgsConstructor
public class GameGroupController {

    private final GameGroupService gameGroupService;

    @PostMapping
    public ResponseEntity<GameGroupReadOnlyDTO> create(@AuthenticationPrincipal User currentUser,
                                                       @Valid @RequestBody GameGroupInsertDTO dto) {
        GameGroupReadOnlyDTO created = gameGroupService.create(currentUser.getUuid(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public PagedModel<GameGroupReadOnlyDTO> getAll(
            @RequestParam(required = false) Long gameSystemId,
            @RequestParam(required = false) SessionMode mode,
            @RequestParam(required = false) Boolean hasFreeSlot,
            @RequestParam(required = false) Boolean needsGm,
            @ParameterObject
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return new PagedModel<>(gameGroupService.getAll(
                gameSystemId, mode, hasFreeSlot, needsGm, pageable));
    }

    @GetMapping("/{uuid}")
    public GameGroupReadOnlyDTO getByUuid(@PathVariable UUID uuid) {
        return gameGroupService.getByUuid(uuid);
    }

    @DeleteMapping("/{uuid}/members/{userUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable UUID uuid,
                             @PathVariable UUID userUuid,
                             @AuthenticationPrincipal User currentUser) {
        gameGroupService.removeMember(uuid, userUuid, currentUser.getUuid());
    }

    @PutMapping("/{uuid}/owner")
    public GameGroupReadOnlyDTO transferOwnership(@PathVariable UUID uuid,
                                                  @AuthenticationPrincipal User currentUser,
                                                  @Valid @RequestBody OwnershipTransferDTO dto) {
        return gameGroupService.transferOwnership(uuid, currentUser.getUuid(), dto);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID uuid,
                       @AuthenticationPrincipal User currentUser) {
        gameGroupService.delete(uuid, currentUser.getUuid());
    }
}
