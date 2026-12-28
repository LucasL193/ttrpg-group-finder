package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.UserInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.UserReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.mapper.UserMapper;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import gr.aueb.cf.ttrpgfinder.model.Role;
import gr.aueb.cf.ttrpgfinder.repository.RoleRepository;
import gr.aueb.cf.ttrpgfinder.exception.ForbiddenActionException;
import gr.aueb.cf.ttrpgfinder.exception.ResourceNotFoundException;
import gr.aueb.cf.ttrpgfinder.model.enums.AccountStatus;
import java.util.UUID;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Transactional
    public UserReadOnlyDTO register(UserInsertDTO dto) {
        // 1. normalize email
        String email = dto.email().toLowerCase(Locale.ROOT);

        // 2. username taken?
        if (userRepository.existsByUsername(dto.username())) {
            throw new EntityAlreadyExistsException("Username already exists");
        }

        // 3. email taken?
        if (userRepository.existsByEmail(email)) {
            throw new EntityAlreadyExistsException("Email already exists");
        }

        // 4. build the user, with hashed password
        User user = userMapper.toEntity(dto);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.password()));

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Role USER not found"));
        user.setRole(userRole);

        // 5. save
        User savedUser = userRepository.save(user);

        // 6. return without the password
        return userMapper.toReadOnlyDTO(savedUser);
    }

    @Transactional
    public void ban(UUID userUuid) {
        changeStatus(userUuid, AccountStatus.BANNED);
    }

    @Transactional
    public void unban(UUID userUuid) {
        changeStatus(userUuid, AccountStatus.ACTIVATED);
    }

    private void changeStatus(UUID userUuid, AccountStatus status) {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole().getName().equals("ADMIN")) {
            throw new ForbiddenActionException("Admins cannot be banned or unbanned");
        }

        user.setAccountStatus(status);
    }
}