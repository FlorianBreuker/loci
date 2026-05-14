package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostDetailedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostMapPinDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
                SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostMapPinDto(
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
            """)
    List<PostMapPinDto> findFriendsPostsAsPins(@Param("username") String username);

    /**
     * Finds a post by their id.
     * * @param id the id to search for
     *
     * @return an Optional containing the Post if found, or empty if not.
     */
    @Override
    Optional<Post> findById(Long id);
}
