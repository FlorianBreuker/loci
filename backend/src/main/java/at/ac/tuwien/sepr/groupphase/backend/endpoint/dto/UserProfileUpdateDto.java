package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record UserProfileUpdateDto(
    @Size(max = 255, message = "Display name must be under 255 characters")
    String displayName,

    MultipartFile avatar,

    @Size(max = 1000, message = "Biography must be under 1000 characters")
    String biography,

    String[] preferences,

    String[] locations
) {
}
