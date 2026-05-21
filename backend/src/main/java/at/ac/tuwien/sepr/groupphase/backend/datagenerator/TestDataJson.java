package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TestDataJson(
    String id,
    String description,
    String imageUrl,
    String mediumUrl,
    String thumbUrl,
    List<String> tags,
    @JsonProperty("location_tags") List<String> locationTags,
    ExifData exif,
    String unsplashUrl
) {
}
