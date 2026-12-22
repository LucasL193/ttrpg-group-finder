package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.LfgPostInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.LfgPostReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.LfgPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lfg-posts")
@RequiredArgsConstructor
public class LfgPostController {

    private final LfgPostService lfgPostService;

    @PostMapping
    public ResponseEntity<LfgPostReadOnlyDTO> create(@Valid @RequestBody LfgPostInsertDTO dto) {
        LfgPostReadOnlyDTO created = lfgPostService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{uuid}")
    public LfgPostReadOnlyDTO getByUuid(@PathVariable UUID uuid) {
        return lfgPostService.getByUuid(uuid);
    }
}