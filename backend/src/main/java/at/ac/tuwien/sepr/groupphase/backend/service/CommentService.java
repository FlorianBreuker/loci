package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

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
    void delete(String username, long id);

}
