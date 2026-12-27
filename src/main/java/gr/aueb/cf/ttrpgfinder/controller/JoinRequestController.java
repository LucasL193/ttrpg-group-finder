package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.JoinRequestInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.JoinRequestReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.JoinRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    @PostMapping("/game-groups/{groupUuid}/join-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public JoinRequestReadOnlyDTO create(@PathVariable UUID groupUuid,
                                         @AuthenticationPrincipal User currentUser,
                                         @Valid @RequestBody JoinRequestInsertDTO dto) {
        return joinRequestService.create(groupUuid, currentUser.getUuid(), dto);
    }

    @GetMapping("/game-groups/{groupUuid}/join-requests")
    public List<JoinRequestReadOnlyDTO> getPending(@PathVariable UUID groupUuid,
                                                   @AuthenticationPrincipal User currentUser) {
        return joinRequestService.getPending(groupUuid, currentUser.getUuid());
    }

    @PostMapping("/join-requests/{requestUuid}/accept")
    public JoinRequestReadOnlyDTO accept(@PathVariable UUID requestUuid,
                                         @AuthenticationPrincipal User currentUser) {
        return joinRequestService.accept(requestUuid, currentUser.getUuid());
    }

    @PostMapping("/join-requests/{requestUuid}/reject")
    public JoinRequestReadOnlyDTO reject(@PathVariable UUID requestUuid,
                                         @AuthenticationPrincipal User currentUser) {
        return joinRequestService.reject(requestUuid, currentUser.getUuid());
    }
}
