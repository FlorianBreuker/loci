package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.List;

public interface CommentService {

    /**
     * Create a comment.
     *
     * @param username user that creates the comment
     * @param commentCreateDto comment data
     * @return the created CommentDetailDto
     * @throws ValidationException if input data is invalid
     * @throws ConflictException if the parent comment does not belong to the given post
     */
    CommentDetailDto create(String username, CommentCreateDto commentCreateDto) throws ValidationException, ConflictException;

    /**
     * Deletes a comment.
     *
     * @param username user that wants to delete the comment
     * @param id the comment to delete
     */
    void delete(String username, Long id);

    /**
     * Deletes a comment as an admin.
     *
     * @param id the comment to delete
     */
    void deleteAsAdmin(Long id);

    /**
     * fetches the comments and their replies till the depth.
     *
     * @param id post of which to retrieve the comments
     * @param depth the depth of the replies to fetch
     * @return the comments and their replies of the post
     * @throws ValidationException if depth < 1
     */
    List<CommentThreadDto> getCommentsByPost(Long id, Integer depth) throws ValidationException;

    /**
     * fetches the replies of a comment till the depth.
     *
     * @param id comment of which to retrieve the replies
     * @param depth the depth of the replies to fetch
     * @return the replies of the comment
     * @throws ValidationException if depth < 1
     */
    List<CommentThreadDto> getCommentReplies(Long id, Integer depth) throws ValidationException;
}
