package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostTagUsageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.PostTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface PostTagRepository extends JpaRepository<PostTag, Long> {

    @Query("""
                SELECT pt.tag.name
                FROM PostTag pt
                WHERE pt.post.createdAt >= :from
                  AND pt.tag.type = :type
                GROUP BY pt.tag.name
                ORDER BY COUNT(DISTINCT pt.post.id) DESC
            """)
    List<String> findMostUsedContentTagsSince(
        @Param("from") OffsetDateTime from,
        @Param("type") TagType type,
        Pageable pageable
    );

}
