package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.TagGenerationTask;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TagGenerationTaskRepository extends JpaRepository<TagGenerationTask, Long> {
    List<TagGenerationTask> findByStatusAndNextAttemptAtBefore(TaskStatus status, LocalDateTime time);
}