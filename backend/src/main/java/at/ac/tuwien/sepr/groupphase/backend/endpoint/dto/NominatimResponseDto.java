package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NominatimResponseDto(
    Address address,
    @JsonProperty("boundingbox") List<String> boundingBox
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(
        String city,
        String town,
        String village,
        String state,
        String country
    ) {}
}