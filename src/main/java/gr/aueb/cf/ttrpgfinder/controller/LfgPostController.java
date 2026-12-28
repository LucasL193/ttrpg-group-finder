package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.LfgPostInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.LfgPostReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.LfgPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import gr.aueb.cf.ttrpgfinder.model.enums.LfgRole;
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
@RequestMapping("/api/lfg-posts")
@RequiredArgsConstructor
public class LfgPostController {

    private final LfgPostService lfgPostService;

    @PostMapping
    public ResponseEntity<LfgPostReadOnlyDTO> create(@AuthenticationPrincipal User currentUser,
                                                     @Valid @RequestBody LfgPostInsertDTO dto) {
        LfgPostReadOnlyDTO created = lfgPostService.create(currentUser.getUuid(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public PagedModel<LfgPostReadOnlyDTO> getAll(
            @RequestParam(required = false) Long gameSystemId,
            @RequestParam(required = false) SessionMode mode,
            @RequestParam(required = false) LfgRole lfgRole,
            @ParameterObject
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return new PagedModel<>(lfgPostService.getAll(gameSystemId, mode, lfgRole, pageable));
    }

    @GetMapping("/{uuid}")
    public LfgPostReadOnlyDTO getByUuid(@PathVariable UUID uuid) {
        return lfgPostService.getByUuid(uuid);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID uuid,
                       @AuthenticationPrincipal User currentUser) {
        lfgPostService.delete(uuid, currentUser);
    }
}