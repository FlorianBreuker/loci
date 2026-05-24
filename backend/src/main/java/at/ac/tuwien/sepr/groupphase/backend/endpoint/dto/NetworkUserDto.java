package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

/**
 * Lightweight DTO for representing a user entry in a network list (followers / following).
 * Intentionally excludes all sensitive fields such as email, isAdmin, isBanned, and the
 * database-internal numeric ID.
 *
 * @param username    the unique, URL-safe username
 * @param displayName the human-readable display name
 * @param avatarUrl   publicly accessible URL of the user's avatar image; may be {@code null}
 */
public record NetworkUserDto(
    String username,
    String displayName,
    String avatarUrl
) {}
