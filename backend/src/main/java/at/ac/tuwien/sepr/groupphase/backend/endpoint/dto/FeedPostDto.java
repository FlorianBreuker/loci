package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.OffsetDateTime;

public record FeedPostDto(
    Long id,
    String content,
    OffsetDateTime createdAt,
    String imageUrl,
    String authorUsername,
    String authorDisplayName,
    String authorAvatarUrl
) {
}
