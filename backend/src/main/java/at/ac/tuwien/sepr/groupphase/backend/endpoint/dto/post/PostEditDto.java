package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.post;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record PostEditDto(
    @Size(max = 500, message = "Content must be under 500 characters")
    String content,

    Double longitude,

    Double latitude,

    Integer iso,

    Double shutterSpeed,

    Double aperture,

    Double focalLength,

    @Size(max = 255, message = "Camera must be under 255 characters")
    String camera,

    LocationAccuracy locationAccuracy,

    OffsetDateTime imageCreatedAt
) {
}
