package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.InviteInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.InviteReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.service.InviteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
                                    @AuthenticationPrincipal User currentUser,
                                    @Valid @RequestBody InviteInsertDTO dto) {
        return inviteService.create(groupUuid, currentUser.getUuid(), dto);
    }

    @GetMapping("/invites")
    public List<InviteReadOnlyDTO> getPending(@AuthenticationPrincipal User currentUser) {
        return inviteService.getPending(currentUser.getUuid());
    }

    @PostMapping("/invites/{inviteUuid}/accept")
    public InviteReadOnlyDTO accept(@PathVariable UUID inviteUuid,
                                    @AuthenticationPrincipal User currentUser) {
        return inviteService.accept(inviteUuid, currentUser.getUuid());
    }

    @PostMapping("/invites/{inviteUuid}/reject")
    public InviteReadOnlyDTO reject(@PathVariable UUID inviteUuid,
                                    @AuthenticationPrincipal User currentUser) {
        return inviteService.reject(inviteUuid, currentUser.getUuid());
    }
}