package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.CommentService;
import at.ac.tuwien.sepr.groupphase.backend.service.mapper.CommentMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.Comparator;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserRepository userRepository;
    private final CommentMapper commentMapper;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final int defaultMaxCommentDepth = 100;

    public CommentServiceImpl(ApplicationUserRepository userRepository, CommentMapper commentMapper, PostRepository postRepository, CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    @Transactional
    public CommentDetailDto create(String username, CommentCreateDto commentCreateDto) throws ValidationException, ConflictException {
        LOGGER.trace("create({})", commentCreateDto);

        ApplicationUser author = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        Post post = postRepository.findById(commentCreateDto.postId()).orElseThrow(() -> new NotFoundException(
            "No post found with id: " + commentCreateDto.postId()));

        Comment comment = commentMapper.commentCreateDtoToEntity(commentCreateDto);

        comment.setAuthor(author);

        if (commentCreateDto.parentId() != null) {
            Comment parent = commentRepository.findById(commentCreateDto.parentId())
                .orElseThrow(() -> new NotFoundException(
                    "No parent comment found with id: " + commentCreateDto.parentId()));

            if (!parent.getPost().getId().equals(post.getId())) {
                throw new ConflictException(
                    "Comment reply conflict",
                    List.of("Parent comment does not belong to the given post.")
                );
            }

            parent.addReply(comment);
        } else {
            post.addComment(comment);
        }

        Comment savedComment = commentRepository.save(comment);

        return commentMapper.commentEntityToCommentDto(savedComment);
    }

    @Override
    @Transactional
    public void delete(String username, Long id) {
        LOGGER.trace("delete({}) as user ({})", id, username);

        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No comment found with id: " + id));

        boolean isCommentAuthor = comment.getAuthor().getUsername().equalsIgnoreCase(username);
        boolean isPostAuthor = comment.getPost().getAuthor().getUsername().equalsIgnoreCase(username);

        if (!isCommentAuthor && !isPostAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to delete this comment");
        }

        if (comment.getParent() != null) {
            comment.getParent().getReplies().remove(comment);
        } else {
            comment.getPost().getComments().remove(comment);
        }

        commentRepository.delete(comment);
    }

    @Override
    @Transactional
    public void deleteAsAdmin(Long id) {
        LOGGER.trace("deleteAsAdmin({})", id);

        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No comment found with id: " + id));

        if (comment.getParent() != null) {
            comment.getParent().getReplies().remove(comment);
        } else {
            comment.getPost().getComments().remove(comment);
        }

        commentRepository.delete(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentThreadDto> getCommentsByPost(Long id, Integer depth) throws ValidationException {
        LOGGER.trace("getCommentsByPost id:({})", id);

        validateDepth(depth);

        int resolvedDepth = depth == null ? defaultMaxCommentDepth : depth;

        if (!postRepository.existsById(id)) {
            throw new NotFoundException("No post found with id: " + id);
        }

        return commentRepository.findByPostIdAndParentIsNullOrderByCreatedAtDesc(id).stream()
            .map(comment -> commentMapper.commentEntityToThreadDto(comment, resolvedDepth))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentThreadDto> getCommentReplies(Long id, Integer depth) throws ValidationException {
        LOGGER.trace("getCommentReplies id:({})", id);

        validateDepth(depth);

        int resolvedDepth = depth == null ? defaultMaxCommentDepth : depth;

        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No comment found with id: " + id));

        return comment.getReplies().stream()
            .sorted(Comparator.comparing(Comment::getCreatedAt).reversed())
            .map(replies -> commentMapper.commentEntityToThreadDto(replies, resolvedDepth))
            .toList();
    }

    private void validateDepth(Integer depth) throws ValidationException {
        if (depth != null && depth <= 0) {
            throw new ValidationException(
                "Validation of comment depth failed",
                List.of("Depth must be greater than 0")
            );
        }
    }
}
