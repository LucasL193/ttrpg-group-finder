package gr.aueb.cf.ttrpgfinder.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record UserInsertDTO(
        @NotBlank @Size(min = 3, max = 50)
        String username,

        @NotBlank @Email @Size(max = 254)
        String email,

        @NotBlank @Size(min = 8, max = 72)
        String password,

        @NotBlank @Size(max = 100)
        String name,

        @NotBlank @Size(max = 100)
        String surname,

        @Size(max = 100)
        String country,

        @Size(max = 50)
        String language
) {
    @JsonIgnore
    @AssertTrue(message = "Password is too long. Use up to 72 Latin characters or 36 Greek characters")
    public boolean isPasswordWithinByteLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
