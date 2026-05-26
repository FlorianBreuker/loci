package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record LikeStatusDto(
    int likeCount,
    boolean likedByCurrentUser
) {}