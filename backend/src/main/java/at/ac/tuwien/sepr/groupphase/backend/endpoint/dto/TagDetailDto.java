package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;

public record TagDetailDto(String name, TagType type) {
}
