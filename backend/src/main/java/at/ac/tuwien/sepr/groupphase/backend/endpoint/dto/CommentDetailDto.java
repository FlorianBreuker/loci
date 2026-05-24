package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record CommentDetailDto(
    Long id,
    String content,
    LocalDateTime createdAt, 
    String authorUsername,
    String authorDisplayName,
    String authorAvatarUrl,
    Long postId,
    Long parentId
) {
}
