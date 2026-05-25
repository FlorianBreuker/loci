package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostDetailedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FeedPostDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LikeStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.post.PostEditDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.data.domain.Slice;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

public interface PostService {
    /**
     * Creates a new post with an attached image.
     *
     * @param postCreateDto the data of the post to create
     * @param username      the username of the currently authenticated user
     * @return a summary of the created post
     */
    PostSummaryDto createPost(PostCreateDto postCreateDto, String username)
        throws ValidationException, UsernameNotFoundException;

    /**
     * Edit an existing post.
     *
     * @param postEditDto the updated data of the post
     * @return a summary of the updated post
     */
    PostSummaryDto editPost(Long id, PostEditDto postEditDto, String username)
        throws ValidationException, ConflictException;

    /**
     * Get a single post entry by id.
     *
     * @param id the id of the post entry
     * @return the post entry
     */
    PostDetailedDto getPost(Long id) throws NotFoundException;

    /**
     * Get all posts.
     *
     * @return all the posts
     */
    List<PostDetailedDto> getAll();

    /**
     * Get the feed for one user with posts from followed accounts only, sorted by recency.
     *
     * @param username authenticated username
     * @return followed-account feed entries
     */
    Slice<FeedPostDto> getFollowedFeed(String username, int page, int size) throws ValidationException;

    /**
     * Deletes a post by id.
     *
     * @param id the id of the post to delete
     * @param username the authenticated user attempting the deletion
     * @throws NotFoundException if no post exists with the given id
     * @throws AccessDeniedException if the caller is not the posts author
     */
    void deletePost(Long id, String username) throws NotFoundException, AccessDeniedException;

    /**
     * Toggles a like on a post for the specified user and updates
     * the user's hidden recommendation tags.
     *
     * @param postId the ID of the post to like/unlike
     * @param username the user performing the action
     * @return the updated like status
     * @throws NotFoundException if user or post does not exist
     */
    LikeStatusDto toggleLike(Long postId, String username) throws NotFoundException;

    /**
     * Returns the like count and whether the given user has liked the post.
     *
     * @param postId the ID of the post
     * @param username the authenticated user
     * @return like status DTO
     * @throws NotFoundException if user or post does not exist
     */
    LikeStatusDto getLikeStatus(Long postId, String username) throws NotFoundException;

    /**
     * Deletes a post by id as an admin.
     *
     * @param id the id of the post to delete
     * @throws NotFoundException if no post exists with the given id
     * @throws AccessDeniedException if the caller is not an admin
     */
    void deletePostAsAdmin(Long id) throws NotFoundException;

}