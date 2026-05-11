package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PostSummaryDto(
    Long id,
    String content,
    LocalDateTime createdAt,
    String imageUrl,
    List<String> tags,
    Double latitude,
    Double longitude
) {}