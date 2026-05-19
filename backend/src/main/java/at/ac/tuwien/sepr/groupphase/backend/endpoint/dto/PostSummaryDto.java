package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.OffsetDateTime;

public record PostSummaryDto(
    Long id,
    String content,
    OffsetDateTime createdAt,
    String imageUrl,
    Double latitude,
    Double longitude
) {
}