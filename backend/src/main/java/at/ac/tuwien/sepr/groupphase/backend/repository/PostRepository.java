package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPin;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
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
}
