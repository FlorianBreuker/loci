package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

/**
 * DTO for the public profile view of a user (US4).
 * Intentionally separate from {@link UserProfileDto} to avoid exposing
 * sensitive fields (email, isAdmin, isBanned) in the public profile endpoint.
 *
 * @param username       the unique username
 * @param displayName    the display name
 * @param avatarUrl      URL of the user's avatar image
 * @param biography      the user's bio text
 * @param postCount      total number of posts by this user
 * @param followerCount  number of users following this user
 * @param followingCount number of users this user follows
 * @param isFollowing    true if the requesting user is following this profile
 * @param recentPosts    up to 9 most recent posts for the profile grid
 */
public record UserProfileDetailDto(
    String username,
    String displayName,
    String avatarUrl,
    String biography,
    int postCount,
    int followerCount,
    int followingCount,
    Boolean isFollowing,
    Boolean isBanned,
    List<PostSummaryDto> recentPosts
) {
}