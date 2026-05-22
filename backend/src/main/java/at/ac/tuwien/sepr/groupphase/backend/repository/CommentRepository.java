package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("""
            SELECT c
            FROM Comment c
            WHERE c.post.id = :postId
              AND c.parent IS NULL
            ORDER BY c.createdAt DESC
            """)
    List<Comment> findByPostIdAndParentIsNullOrderByCreatedAtDesc(
        @Param("postId") Long id
    );
}
