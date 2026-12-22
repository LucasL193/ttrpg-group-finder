package gr.aueb.cf.ttrpgfinder.mapper;

import gr.aueb.cf.ttrpgfinder.dto.LfgPostInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.LfgPostReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.GameSystem;
import gr.aueb.cf.ttrpgfinder.model.LfgPost;
import gr.aueb.cf.ttrpgfinder.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

@Component
@RequiredArgsConstructor
public class LfgPostMapper {

    private final GameSystemMapper gameSystemMapper;

    public LfgPost toEntity(LfgPostInsertDTO dto, User user, Set<GameSystem> gameSystems) {
        LfgPost post = new LfgPost();
        post.setUser(user);
        post.setGameSystems(new HashSet<>(gameSystems));
        post.setGameFrequency(dto.gameFrequency());
        post.setExperience(dto.experience());
        post.setLfgRole(dto.lfgRole());
        post.setTimezone(ZoneId.of(dto.timezone()));
        post.setDescription(dto.description());
        post.setModes(new HashSet<>(dto.modes()));
        post.setLocation(dto.location());
        if (dto.days() != null) {
            post.setDays(new HashSet<>(dto.days()));
        }
        return post;
    }

    public LfgPostReadOnlyDTO toReadOnlyDTO(LfgPost post) {
        return new LfgPostReadOnlyDTO(
                post.getUuid(),
                post.getUser().getUuid(),
                post.getUser().getUsername(),
                post.getUser().getCountry(),
                post.getUser().getLanguage(),
                post.getGameSystems().stream()
                        .sorted(Comparator.comparing(GameSystem::getName))
                        .map(gameSystemMapper::toReadOnlyDTO)
                        .toList(),
                post.getGameFrequency(),
                post.getExperience(),
                post.getLfgRole(),
                post.getTimezone().getId(),
                post.getDescription(),
                new TreeSet<>(post.getModes()),
                post.getLocation(),
                new TreeSet<>(post.getDays())
        );
    }
}
