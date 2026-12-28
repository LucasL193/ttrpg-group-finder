package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.UserInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.UserReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserReadOnlyDTO> register(@Valid @RequestBody UserInsertDTO dto) {
        UserReadOnlyDTO created = userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{uuid}/ban")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ban(@PathVariable UUID uuid) {
        userService.ban(uuid);
    }

    @PostMapping("/{uuid}/unban")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unban(@PathVariable UUID uuid) {
        userService.unban(uuid);
    }
}
