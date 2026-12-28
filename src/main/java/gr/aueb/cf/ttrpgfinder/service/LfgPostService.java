package gr.aueb.cf.ttrpgfinder.service;

import gr.aueb.cf.ttrpgfinder.dto.LfgPostInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.LfgPostReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.exception.EntityAlreadyExistsException;
import gr.aueb.cf.ttrpgfinder.exception.InvalidInputException;
import gr.aueb.cf.ttrpgfinder.exception.ResourceNotFoundException;
import gr.aueb.cf.ttrpgfinder.mapper.LfgPostMapper;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import gr.aueb.cf.ttrpgfinder.model.LfgPost;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import gr.aueb.cf.ttrpgfinder.repository.GameSystemRepository;
import gr.aueb.cf.ttrpgfinder.repository.LfgPostRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import gr.aueb.cf.ttrpgfinder.model.enums.LfgRole;
import gr.aueb.cf.ttrpgfinder.specification.LfgPostSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import gr.aueb.cf.ttrpgfinder.exception.ForbiddenActionException;

import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LfgPostService {

    private final LfgPostRepository lfgPostRepository;
    private final UserRepository userRepository;
    private final GameSystemRepository gameSystemRepository;
    private final LfgPostMapper lfgPostMapper;

    @Transactional
    public LfgPostReadOnlyDTO create(UUID userUuid, LfgPostInsertDTO dto) {
        // 1. valid timezone?
        if (!ZoneId.getAvailableZoneIds().contains(dto.timezone())) {
            throw new InvalidInputException("Invalid timezone: " + dto.timezone());
        }

        // 2. in-person play needs a location
        if (dto.modes().contains(SessionMode.IN_PERSON)
                && (dto.location() == null || dto.location().isBlank())) {
            throw new InvalidInputException("Location is required for in-person play");
        }

        // 3. user exists?
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 4. one post per user
        if (lfgPostRepository.existsByUser(user)) {
            throw new EntityAlreadyExistsException("User already has an LFG post");
        }

        // 5. all game systems exist?
        Set<GameSystem> gameSystems =
                new HashSet<>(gameSystemRepository.findAllById(dto.gameSystemIds()));
        if (gameSystems.size() != dto.gameSystemIds().size()) {
            throw new ResourceNotFoundException("Game system not found");
        }

        // 6. save and return
        LfgPost saved = lfgPostRepository.save(lfgPostMapper.toEntity(dto, user, gameSystems));
        return lfgPostMapper.toReadOnlyDTO(saved);
    }

    @Transactional(readOnly = true)
    public LfgPostReadOnlyDTO getByUuid(UUID uuid) {
        LfgPost post = lfgPostRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("LFG post not found"));
        return lfgPostMapper.toReadOnlyDTO(post);
    }

    @Transactional(readOnly = true)
    public Page<LfgPostReadOnlyDTO> getAll(Long gameSystemId, SessionMode mode,
                                           LfgRole lfgRole, Pageable pageable) {
        Specification<LfgPost> spec = Specification.allOf(
                LfgPostSpecifications.hasGameSystem(gameSystemId),
                LfgPostSpecifications.hasMode(mode),
                LfgPostSpecifications.hasLfgRole(lfgRole));

        return lfgPostRepository.findAll(spec, pageable)
                .map(lfgPostMapper::toReadOnlyDTO);
    }

    @Transactional
    public void delete(UUID postUuid, User currentUser) {
        LfgPost post = lfgPostRepository.findByUuid(postUuid)
                .orElseThrow(() -> new ResourceNotFoundException("LFG post not found"));

        boolean canDeleteAny = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("DELETE_ANY_LFG_POST"));
        boolean isAuthor = post.getUser().getId().equals(currentUser.getId());

        if (!canDeleteAny && !isAuthor) {
            throw new ForbiddenActionException("Only the author or an admin can delete the post");
        }

        lfgPostRepository.delete(post);
    }
}
