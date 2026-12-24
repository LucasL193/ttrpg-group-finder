package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.InviteInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.InviteReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.InviteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InviteController {

    private final InviteService inviteService;

    @PostMapping("/game-groups/{groupUuid}/invites")
    @ResponseStatus(HttpStatus.CREATED)
    public InviteReadOnlyDTO create(@PathVariable UUID groupUuid,
                                    @RequestParam UUID ownerUuid,
                                    @Valid @RequestBody InviteInsertDTO dto) {
        return inviteService.create(groupUuid, ownerUuid, dto);
    }

    @GetMapping("/invites")
    public List<InviteReadOnlyDTO> getPending(@RequestParam UUID userUuid) {
        return inviteService.getPending(userUuid);
    }

    @PostMapping("/invites/{inviteUuid}/accept")
    public InviteReadOnlyDTO accept(@PathVariable UUID inviteUuid,
                                    @RequestParam UUID userUuid) {
        return inviteService.accept(inviteUuid, userUuid);
    }

    @PostMapping("/invites/{inviteUuid}/reject")
    public InviteReadOnlyDTO reject(@PathVariable UUID inviteUuid,
                                    @RequestParam UUID userUuid) {
        return inviteService.reject(inviteUuid, userUuid);
    }
}