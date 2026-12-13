package gr.aueb.cf.ttrpgfinder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GameSystemInsertDTO(@NotBlank(message = "Name is required")
                                  @Size(max = 255, message = "Name must be at most 255 characters")
                                  String name) {
}
