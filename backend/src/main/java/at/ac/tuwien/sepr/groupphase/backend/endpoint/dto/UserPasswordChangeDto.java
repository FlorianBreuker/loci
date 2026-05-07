package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserPasswordChangeDto(
    @NotNull(message = "Current password must not be null")
    @Size(min = 8, max = 255, message = "Current password must contain between 8 and 255 characters")
    String currentPassword,
    @NotNull(message = "New password must not be null")
    @Size(min = 8, max = 255, message = "New password must contain between 8 and 255 characters")
    String newPassword
) {
}
