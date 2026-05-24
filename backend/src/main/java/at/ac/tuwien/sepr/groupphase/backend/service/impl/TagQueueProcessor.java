package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.PostTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.TagGenerationTask;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TaskStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagGenerationTaskRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.GeminiService;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TagQueueProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TagQueueProcessor.class);
    private final TagGenerationTaskRepository taskRepository;
    private final PostRepository postRepository;
    private final GeminiService geminiService;
    private final TagService tagService;

    public TagQueueProcessor(TagGenerationTaskRepository taskRepository, PostRepository postRepository, GeminiService geminiService, TagService tagService) {
        this.taskRepository = taskRepository;
        this.postRepository = postRepository;
        this.geminiService = geminiService;
        this.tagService = tagService;
    }

    // Run every 15 seconds (15000 milliseconds)
    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void processPendingTasks() {
        List<TagGenerationTask> pendingTasks = taskRepository.findByStatusAndNextAttemptAtBefore(TaskStatus.PENDING, LocalDateTime.now());

        for (TagGenerationTask task : pendingTasks) {
            try {
                LOGGER.info("Processing tag generation task for Post ID: {}", task.getPostId());
                task.setStatus(TaskStatus.PROCESSING);
                taskRepository.saveAndFlush(task);

                Post post = postRepository.findById(task.getPostId()).orElse(null);
                if (post == null || post.getImage() == null) {
                    task.setStatus(TaskStatus.FAILED);
                    continue;
                }

                List<String> generatedTags = geminiService.generateTagsFromImageUrl(post.getImage().getMediumUrl());

                for (String tagString : generatedTags) {
                    Tag tag = tagService.getOrCreateTag(tagString, TagType.CONTENT);
                    PostTag postTag = new PostTag();
                    postTag.setTag(tag);
                    postTag.setGenerated(true);
                    post.addPostTag(postTag);
                }
                postRepository.save(post);
                task.setStatus(TaskStatus.COMPLETED);
                LOGGER.info("Successfully completed task for Post ID: {}", task.getPostId());

            } catch (Exception e) {
                LOGGER.warn("Task for Post ID: {} failed. Attempt: {}", task.getPostId(), task.getAttempts() + 1, e);
                handleRetry(task);
            }
        }
    }

    private void handleRetry(TagGenerationTask task) {
        task.setAttempts(task.getAttempts() + 1);
        if (task.getAttempts() >= 5) {
            LOGGER.error("Task for Post ID: {} permanently failed after 5 attempts.", task.getPostId());
            task.setStatus(TaskStatus.FAILED);
        } else {
            long retryDelayMinutes = (long) Math.pow(2, task.getAttempts() - 1);
            task.setNextAttemptAt(LocalDateTime.now().plusMinutes(retryDelayMinutes));
            task.setStatus(TaskStatus.PENDING);
        }
    }
}