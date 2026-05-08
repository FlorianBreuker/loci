package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record UserProfileUpdateDto(
    @Size(max = 255, message = "Display name must be under 255 characters")
    String displayName,
    MultipartFile avatar
) {
}
