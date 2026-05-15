package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.List;

public record UserProfileDto(Long id, String username, String displayName, String avatarUrl,
                             String email, LocalDateTime dateOfBirth, LocalDateTime memberSince, String biography,
                             Boolean isAdmin, Boolean isBanned,
                             List<TagDetailDto> preferences,

                             List<PostSummaryDto> posts) {
}