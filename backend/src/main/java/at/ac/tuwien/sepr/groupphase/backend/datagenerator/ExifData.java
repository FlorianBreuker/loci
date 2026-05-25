package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExifData(
    String model,
    @JsonProperty("exposure_time") Double exposureTime,
    Double aperture,
    @JsonProperty("focal_length") Double focalLength,
    Integer iso,
    Double latitude,
    Double longitude
) {
}
