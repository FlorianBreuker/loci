package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;

import java.time.OffsetDateTime;
import java.util.List;

public record PostDetailedDto(
    Long id,

    String content,

    OffsetDateTime createdAt,

    Double longitude,

    Double latitude,

    Integer iso,

    Double shutterSpeed,

    Double aperture,

    Double focalLength,

    String camera,

    LocationAccuracy locationAccuracy,

    OffsetDateTime imageCreatedAt,

    String imageUrl,

    String username,

    String displayName,

    String avatarUrl,

    List<String> tags
) {
}