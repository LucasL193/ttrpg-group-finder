package gr.aueb.cf.ttrpgfinder.controller;

import gr.aueb.cf.ttrpgfinder.dto.AuthenticationRequestDTO;
import gr.aueb.cf.ttrpgfinder.dto.AuthenticationResponseDTO;
import gr.aueb.cf.ttrpgfinder.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public AuthenticationResponseDTO login(@Valid @RequestBody AuthenticationRequestDTO dto) {
        return authenticationService.authenticate(dto);
    }
}
