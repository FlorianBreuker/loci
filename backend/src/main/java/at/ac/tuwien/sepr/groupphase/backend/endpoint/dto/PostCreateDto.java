package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

public record PostCreateDto(
    @Size(max = 500, message = "Content must be under 500 characters")
    String content,

    @Size(max = 500, message = "Advertiser name must be under 500 characters")
    String advertiser,

    // EXIF and Location Data
    Double longitude,
    Double latitude,
    Integer iso,
    Double shutterSpeed,
    Double aperture,
    Double focalLength,
    String camera,
    LocationAccuracy locationAccuracy,
    LocalDateTime imageCreatedAt,

    @NotNull(message = "An image must be provided")
    MultipartFile image
) {
}