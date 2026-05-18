package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public record CommentDetailDto(
    Long id,
    String content,
    LocalDateTime createdAt, String author,
    Long postId,
    Long parentId
) {
}
