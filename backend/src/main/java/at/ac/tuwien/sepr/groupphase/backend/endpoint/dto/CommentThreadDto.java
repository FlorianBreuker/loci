package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CommentThreadDto(
    Long id,
    String content,
    LocalDateTime createdAt,
    String authorUsername,
    String authorDisplayName,
    String authorAvatarUrl,
    Long postId,
    List<CommentThreadDto> replies
) {}
