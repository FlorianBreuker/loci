package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.OffsetDateTime;

public record MapQueryDto(
    String query,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to
) {
}
