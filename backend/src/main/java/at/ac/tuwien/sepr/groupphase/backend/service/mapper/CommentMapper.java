package at.ac.tuwien.sepr.groupphase.backend.service.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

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
            comment.getPost().getId(),
            comment.getParent() == null ? null : comment.getParent().getId()
        );
    }
}
