package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.JoinRequestInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.JoinRequestReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.JoinRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
                                         @Valid @RequestBody JoinRequestInsertDTO dto) {
        return joinRequestService.create(groupUuid, dto);
    }

    @GetMapping("/game-groups/{groupUuid}/join-requests")
    public List<JoinRequestReadOnlyDTO> getPending(@PathVariable UUID groupUuid,
                                                   @RequestParam UUID ownerUuid) {
        return joinRequestService.getPending(groupUuid, ownerUuid);
    }

    @PostMapping("/join-requests/{requestUuid}/accept")
    public JoinRequestReadOnlyDTO accept(@PathVariable UUID requestUuid,
                                         @RequestParam UUID ownerUuid) {
        return joinRequestService.accept(requestUuid, ownerUuid);
    }

    @PostMapping("/join-requests/{requestUuid}/reject")
    public JoinRequestReadOnlyDTO reject(@PathVariable UUID requestUuid,
                                         @RequestParam UUID ownerUuid) {
        return joinRequestService.reject(requestUuid, ownerUuid);
    }
}
