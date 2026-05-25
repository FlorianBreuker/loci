package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FeedPostDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LikeStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostDetailedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.post.PostEditDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.CommentService;
import at.ac.tuwien.sepr.groupphase.backend.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/posts")
public class PostEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PostService postService;
    private final CommentService commentService;

    public PostEndpoint(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = {"multipart/form-data"})
    public PostSummaryDto create(@Valid @ModelAttribute PostCreateDto postCreateDto, Authentication authentication)
        throws ValidationException, UsernameNotFoundException {
        LOGGER.info("POST /api/v1/posts with image: {}", postCreateDto.image().getOriginalFilename());
        String username = authentication.getName();
        return postService.createPost(postCreateDto, username);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/{id}")
    public PostSummaryDto edit(@PathVariable("id") Long id, @Valid @RequestBody PostEditDto postEditDto, @AuthenticationPrincipal String username)
        throws ValidationException, ConflictException {
        LOGGER.info("PATCH /api/v1/posts with post: {}", id);
        return postService.editPost(id, postEditDto, username);
    }

    @Secured("ROLE_USER")
    @GetMapping("/{id}")
    @Operation(summary = "Get post by id", security = @SecurityRequirement(name = "apiKey"))
    public PostDetailedDto getById(@PathVariable("id") Long id) throws NotFoundException {
        LOGGER.info("GET /api/v1/posts/{}", id);
        return postService.getPost(id);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete post by id", security = @SecurityRequirement(name = "apiKey"))
    public void delete(@PathVariable("id") Long id, @AuthenticationPrincipal String username)
        throws NotFoundException, AccessDeniedException {
        LOGGER.info("DELETE /api/v1/posts/{}", id);
        postService.deletePost(id, username);
    }

    @Secured("ROLE_USER")
    @GetMapping("/feed")
    public Slice<FeedPostDto> getFeed(
        @AuthenticationPrincipal String username,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) throws ValidationException {
        LOGGER.info("GET /api/v1/posts/feed for user {} (page={}, size={})", username, page, size);
        return postService.getFollowedFeed(username, page, size);
    }

    @PermitAll
    @GetMapping("/{id}/comments")
    public List<CommentThreadDto> getCommentsByPost(
        @PathVariable("id") Long id, @RequestParam(name = "depth", required = false) Integer depth)
        throws ValidationException {

        return commentService.getCommentsByPost(id, depth);
    }

    @Secured("ROLE_ADMIN")
    @GetMapping("/all")
    public List<PostDetailedDto> getAllPosts() {
        LOGGER.info("GET /api/v1/posts/all");
        return postService.getAll();
    }

    @Secured("ROLE_USER")
    @GetMapping("/{id}/like")
    public LikeStatusDto getLikeStatus(@PathVariable("id") Long id, @AuthenticationPrincipal String username) throws NotFoundException {
        LOGGER.info("GET /api/v1/posts/{}/like for user: {}", id, username);
        return postService.getLikeStatus(id, username);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/{id}/like")
    public LikeStatusDto toggleLike(@PathVariable("id") Long id, @AuthenticationPrincipal String username) throws NotFoundException {
        LOGGER.info("POST /api/v1/posts/{}/like for user: {}", id, username);
        return postService.toggleLike(id, username);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/admin/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable("id") Long id) throws NotFoundException {
        LOGGER.info("DELETE /api/v1/posts/admin/{}", id);
        postService.deletePostAsAdmin(id);
    }
}
