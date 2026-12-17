package gr.aueb.cf.ttrpgfinder.mapper;

import gr.aueb.cf.ttrpgfinder.dto.UserInsertDTO;
import gr.aueb.cf.ttrpgfinder.dto.UserPublicDTO;
import gr.aueb.cf.ttrpgfinder.dto.UserReadOnlyDTO;
import gr.aueb.cf.ttrpgfinder.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserInsertDTO dto) {
        User user = new User();
        user.setUsername(dto.username());
        user.setName(dto.name());
        user.setSurname(dto.surname());
        user.setCountry(dto.country());
        user.setLanguage(dto.language());
        return user;
    }

    public UserReadOnlyDTO toReadOnlyDTO(User user) {
        return new UserReadOnlyDTO(
                user.getUuid(),
                user.getUsername(),
                user.getEmail(),
                user.getName(),
                user.getSurname(),
                user.getCountry(),
                user.getLanguage()
        );
    }

    public UserPublicDTO toPublicDTO(User user) {
        return new UserPublicDTO(
                user.getUuid(),
                user.getUsername(),
                user.getCountry(),
                user.getLanguage()
        );
    }
}
