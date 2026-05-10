package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostMapPinDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPin;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPin(
                p.id,
                i.latitude,
                i.longitude,
                i.thumbUrl,
                CAST(SIZE(p.likedBy) AS double)
            )
            FROM ApplicationUser u
            JOIN u.following f
            JOIN f.posts p
            LEFT JOIN p.image i
            WHERE u.username = :username
                AND i.latitude IS NOT NULL
                AND i.longitude IS NOT NULL
                AND p.createdAt BETWEEN :fromDate AND :toDate
        """)
    List<MapPostPin> findFriendsPostsAsPins(
        @Param("username") String username,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate
    );

    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPin(
                p.id,
                i.latitude,
                i.longitude,
                i.thumbUrl,
                CAST(SIZE(p.likedBy) AS double)
            )
            FROM Post p
            LEFT JOIN p.image i
            WHERE i.latitude IS NOT NULL
                AND i.longitude IS NOT NULL
                AND p.createdAt BETWEEN :fromDate AND :toDate
        """)
    List<MapPostPin> findAllPostsAsPins(
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        Pageable pageable
    );

    /**
     * Finds a post by their id.
     * * @param id the id to search for
     *
     * @return an Optional containing the Post if found, or empty if not.
     */
    Optional<Post> findById(Long id);

    /**
     * Retrieves all geotagged posts by a given user suitable for profile map display.
     *
     * <p>A post qualifies if:
     * <ul>
     * <li>it has an associated image with non-null latitude and longitude</li>
     * <li>the image's locationAccuracy is not NONE (user has not hidden their location)</li>
     * </ul>
     * MODERATE accuracy posts are included — their coordinates are already fuzzed at upload time.
     *
     * <p>The {@code score} field is a placeholder (1.0) until the recommendation algorithm
     * is implemented. Replace the literal in the constructor expression when the algorithm ships.
     *
     * @param username     the username of the profile being viewed (case-insensitive)
     * @param noneAccuracy the NONE constant used to exclude hidden-location posts
     * @return list of map pin DTOs; empty if the user has no qualifying posts
     */
    @Query("""
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostMapPinDto(
            p.id, i.latitude, i.longitude, i.thumbUrl, 1.0)
        FROM Post p
        JOIN p.image i
        JOIN p.author a
        WHERE LOWER(a.username) = LOWER(:username)
        AND i.latitude IS NOT NULL
        AND i.longitude IS NOT NULL
        AND i.locationAccuracy <> :noneAccuracy
        """)
    List<PostMapPinDto> findMapPinsByUsername(
        @Param("username") String username,
        @Param("noneAccuracy") LocationAccuracy noneAccuracy
    );
}