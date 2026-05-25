package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record CommentCreateDto(
    @NotBlank(message = "Content must not be blank")
    @Size(max = 500, message = "Content must be under 500 characters")
    String content,

    @NotNull(message = "PostId must not be null")
    Long postId,

    Long parentId
) {
}
