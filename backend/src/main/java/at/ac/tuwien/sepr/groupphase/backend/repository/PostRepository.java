package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FeedPostDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto(
               p.id,
               i.latitude,
               i.longitude,
               i.thumbUrl,
               COALESCE((
                   SELECT CAST(SUM(CASE WHEN ut.isHidden = false THEN 2.0 ELSE (0.2 * ut.counter) END) AS double)
                   FROM UserTag ut
                   JOIN ut.tag t
                   JOIN t.postTags pt
                   WHERE ut.user = u AND pt.post = p
               ), 0.0)
            )
            FROM ApplicationUser u
            JOIN u.following f
            JOIN f.posts p
            JOIN p.image i
            WHERE u.username = :username
               AND i.latitude IS NOT NULL
               AND i.longitude IS NOT NULL
               AND i.locationAccuracy <> :noneAccuracy
               AND p.createdAt BETWEEN :fromDate AND :toDate
            GROUP BY p.id, i.latitude, i.longitude, i.thumbUrl, p.createdAt
        """)
    List<MapPostPinDto> findFriendsPostsAsPins(
        @Param("username") String username,
        @Param("fromDate") OffsetDateTime fromDate,
        @Param("toDate") OffsetDateTime toDate,
        @Param("noneAccuracy") LocationAccuracy noneAccuracy
    );

    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto(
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
    List<MapPostPinDto> findAllPostsAsPins(
        @Param("fromDate") OffsetDateTime fromDate,
        @Param("toDate") OffsetDateTime toDate,
        Pageable pageable
    );

    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FeedPostDto(
                p.id,
                p.content,
                p.createdAt,
                COALESCE(i.mediumUrl, i.imageUrl, i.thumbUrl),
                a.username,
                a.displayName,
                a.avatarUrl
            )
            FROM ApplicationUser u
            JOIN u.following f
            JOIN f.posts p
            JOIN p.author a
            LEFT JOIN p.image i
            WHERE LOWER(u.username) = LOWER(:username)
            ORDER BY p.createdAt DESC
        """)
    Slice<FeedPostDto> findFollowedFeedByRecency(@Param("username") String username, Pageable pageable);

    /**
     * Retrieves personalized posts for a user based on their explicit and implicit (hidden) tags.
     * The score is calculated as follows:
     * - Explicit profile tag (isHidden = false): 2.0 points
     * - Implicit hidden tag (isHidden = true): 0.2 points * counter value
     * Posts are sorted by total score (descending) and creation date (newest first).
     */
    @Query("""
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto(
            p.id,
            i.latitude,
            i.longitude,
            i.thumbUrl,
            CAST(SUM(CASE WHEN ut.isHidden = false THEN 2.0 ELSE (0.2 * ut.counter) END) AS double)
        )
        FROM ApplicationUser u
        JOIN u.userTags ut
        JOIN ut.tag t
        JOIN t.postTags pt
        JOIN pt.post p
        JOIN p.image i
        WHERE u.username = :username
            AND i.latitude IS NOT NULL
            AND i.longitude IS NOT NULL
            AND i.locationAccuracy <> :noneAccuracy
            AND p.createdAt BETWEEN :fromDate AND :toDate
        GROUP BY p.id, i.latitude, i.longitude, i.thumbUrl, p.createdAt
        ORDER BY SUM(CASE WHEN ut.isHidden = false THEN 2.0 ELSE (0.2 * ut.counter) END) DESC, p.createdAt DESC
        """)
    List<MapPostPinDto> findForYouPostsAsPins(
        @Param("username") String username,
        @Param("fromDate") OffsetDateTime fromDate,
        @Param("toDate") OffsetDateTime toDate,
        @Param("noneAccuracy") LocationAccuracy noneAccuracy,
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
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto(
            p.id, i.latitude, i.longitude, i.thumbUrl, 1.0)
        FROM Post p
        JOIN p.image i
        JOIN p.author a
        WHERE LOWER(a.username) = LOWER(:username)
        AND i.latitude IS NOT NULL
        AND i.longitude IS NOT NULL
        AND i.locationAccuracy <> :noneAccuracy
        """)
    List<MapPostPinDto> findMapPinsByUsername(
        @Param("username") String username,
        @Param("noneAccuracy") LocationAccuracy noneAccuracy
    );
}
