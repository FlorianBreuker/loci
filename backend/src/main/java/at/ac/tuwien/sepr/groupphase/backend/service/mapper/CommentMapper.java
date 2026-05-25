package at.ac.tuwien.sepr.groupphase.backend.service.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Component
public class CommentMapper {

    public Comment commentCreateDtoToEntity(CommentCreateDto commentCreateDto) {
        Comment comment = new Comment();
        comment.setContent(commentCreateDto.content());
        comment.setCreatedAt(LocalDateTime.now());
        return comment;
    }

    public CommentDetailDto commentEntityToCommentDto(Comment comment) {
        return new CommentDetailDto(
            comment.getId(),
            comment.getContent(),
            comment.getCreatedAt(),
            comment.getAuthor().getUsername(),
            comment.getAuthor().getDisplayName(),
            comment.getAuthor().getAvatarUrl(),
            comment.getPost().getId(),
            comment.getParent() == null ? null : comment.getParent().getId()
        );
    }

    public CommentThreadDto commentEntityToThreadDto(Comment comment, Integer depth) {
        return new CommentThreadDto(
            comment.getId(),
            comment.getContent(),
            comment.getCreatedAt(),
            comment.getAuthor().getUsername(),
            comment.getAuthor().getDisplayName(),
            comment.getAuthor().getAvatarUrl(),
            comment.getPost().getId(),
            depth <= 0
                ? List.of()
                : comment.getReplies().stream()
                .sorted(Comparator.comparing(Comment::getCreatedAt).reversed())
                .map(reply -> commentEntityToThreadDto(reply, depth - 1))
                .toList()
        );
    }
}
