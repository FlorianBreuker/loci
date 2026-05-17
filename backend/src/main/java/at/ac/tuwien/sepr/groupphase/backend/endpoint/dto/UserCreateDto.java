package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record UserCreateDto(
    @NotNull(message = "Email must not be null")
    @Size(max = 255, message = "Email must be under 255 characters")
    String email,

    @NotNull(message = "Password must not be null")
    @Size(min = 8, max = 255, message = "Password must contain between 8 and 255 characters")
    String password,

    @NotNull(message = "Confirm password must not be null")
    @Size(min = 8, max = 255, message = "Confirm password must contain between 8 and 255 characters")
    String confirmPassword,

    @NotNull(message = "Username must not be null")
    @Size(max = 255, message = "Username must be under 255 characters")
    String username,

    @Size(max = 1000, message = "Biography must be under 1000 characters")
    String biography,

    @NotNull(message = "Preferences must not be null")
    String[] preferences,
    @NotNull(message = "Locations must not be null")
    String[] locations,

    MultipartFile avatar
) {
}
