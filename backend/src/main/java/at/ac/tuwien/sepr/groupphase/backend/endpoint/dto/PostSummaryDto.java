package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record PostSummaryDto(
    Long id,
    String content,
    OffsetDateTime createdAt,
    String imageUrl,
    List<String> tags,
    Double latitude,
    Double longitude
) {
}