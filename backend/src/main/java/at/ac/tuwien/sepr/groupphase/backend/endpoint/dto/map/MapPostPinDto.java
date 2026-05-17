package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map;

/**
 * DTO representing a single map pin for the profile map view (US40).
 * Only posts with non-null coordinates and locationAccuracy != NONE are included.
 * MODERATE accuracy posts are included — coordinates are already fuzzed at upload time.
 *
 * @param postId    the ID of the post; required for US41 pin-to-detail navigation
 * @param latitude  the latitude coordinate of the post's image
 * @param longitude the longitude coordinate of the post's image
 * @param thumbUrl  thumbnail URL used as the marker icon (preferred over imageUrl for performance)
 * @param score     algorithm relevance score used to scale the marker size;
 *                  placeholder value 1.0 until the recommendation algorithm is implemented
 */
public record MapPostPinDto(
    Long postId,
    Double latitude,
    Double longitude,
    String thumbUrl,
    double score
) {
}
