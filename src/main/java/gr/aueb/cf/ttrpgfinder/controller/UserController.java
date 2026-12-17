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
}
