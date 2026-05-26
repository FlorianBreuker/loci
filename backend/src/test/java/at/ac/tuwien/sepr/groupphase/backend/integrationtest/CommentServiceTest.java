package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Transactional
public class CommentServiceTest implements TestData {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ApplicationUserRepository userRepository;

    private ApplicationUser testUser;
    private Post testPost;
    private Comment testComment;

    @BeforeEach
    public void setup() {
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new ApplicationUser();
        testUser.setEmail(DEFAULT_USER_EMAIL);
        testUser.setUsername(DEFAULT_USER_USERNAME);
        testUser.setDisplayName(DEFAULT_USER_USERNAME);
        testUser.setPassword("password123");
        testUser.setMemberSince(LocalDateTime.now());
        testUser = userRepository.save(testUser);

        Post post = new Post();
        post.setContent(TEST_POST_CONTENT);
        post.setCreatedAt(OffsetDateTime.now());
        post.setAuthor(testUser);
        testPost = postRepository.save(post);

        testComment = new Comment();
        testComment.setContent(TEST_TOP_COMMENT_CONTENT);
        testComment.setCreatedAt(LocalDateTime.now().minusMinutes(1));
        testComment.setAuthor(testUser);
        testPost.addComment(testComment);
        testComment = commentRepository.save(testComment);
    }

    @Test
    public void givenValidComment_whenCreate_thenCommentIsSavedAndDtoReturned() throws Exception {
        CommentCreateDto createDto = new CommentCreateDto(
            TEST_COMMENT_CONTENT,
            testPost.getId(),
            null
        );

        CommentDetailDto result = commentService.create(testUser.getUsername(), createDto);

        assertAll(
            () -> assertNotNull(result.id()),
            () -> assertEquals(TEST_COMMENT_CONTENT, result.content()),
            () -> assertEquals(DEFAULT_USER_USERNAME, result.authorUsername()),
            () -> assertEquals(testPost.getId(), result.postId()),
            () -> assertNull(result.parentId()),
            () -> assertNotNull(result.createdAt())
        );

        Comment savedComment = commentRepository.findById(result.id()).orElseThrow();

        assertAll(
            () -> assertEquals(TEST_COMMENT_CONTENT, savedComment.getContent()),
            () -> assertEquals(testUser.getId(), savedComment.getAuthor().getId()),
            () -> assertEquals(testPost.getId(), savedComment.getPost().getId()),
            () -> assertNull(savedComment.getParent())
        );
    }


    @Test
    public void givenNonExistingPost_whenCreateComment_thenThrowsNotFoundException() {
        CommentCreateDto createDto = new CommentCreateDto(
            TEST_COMMENT_CONTENT,
            -1L,
            null
        );

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> commentService.create(testUser.getUsername(), createDto)
        );

        assertTrue(exception.getMessage().contains("No post found with id"));
        assertEquals(1, commentRepository.count());
    }

    @Test
    public void givenOwnComment_whenDelete_thenCommentIsDeleted() {

        commentService.delete(testUser.getUsername(), testComment.getId());

        assertFalse(commentRepository.existsById(testComment.getId()));
    }


    @Test
    public void givenNonExistingComment_whenDelete_thenThrowsNotFoundException() {
        long nonExistingCommentId = -1L;

        assertThrows(
            NotFoundException.class,
            () -> commentService.delete(testUser.getUsername(), nonExistingCommentId)
        );
    }

    @Test
    public void givenCommentWithReply_whenGetCommentReplies_thenRepliesReturned() throws Exception {


        Comment replyComment = new Comment();
        replyComment.setContent(TEST_REPLY_COMMENT_CONTENT);
        replyComment.setCreatedAt(LocalDateTime.now());
        replyComment.setAuthor(testUser);
        testComment.addReply(replyComment);
        Comment savedReplyComment = commentRepository.save(replyComment);

        List<CommentThreadDto> result =
            commentService.getCommentReplies(testComment.getId(), null);

        assertEquals(1, result.size());
        assertEquals(savedReplyComment.getId(), result.getFirst().id());
        assertEquals(TEST_REPLY_COMMENT_CONTENT, result.getFirst().content());
        assertEquals(DEFAULT_USER_USERNAME, result.getFirst().authorUsername());
        assertEquals(testPost.getId(), result.getFirst().postId());
    }

    @Test
    public void givenNonExistingComment_whenGetCommentReplies_thenThrowsNotFoundException() {
        assertThrows(
            NotFoundException.class,
            () -> commentService.getCommentReplies(-1L, null)
        );
    }
    @Test
    public void givenExistingReplyComment_whenDeleteAsAdmin_thenCommentIsDeletedAndRemovedFromParent() {
        Comment replyComment = new Comment();
        replyComment.setContent(TEST_REPLY_COMMENT_CONTENT);
        replyComment.setCreatedAt(LocalDateTime.now());
        replyComment.setAuthor(testUser);
        testComment.addReply(replyComment);
        replyComment = commentRepository.save(replyComment);

        Long replyId = replyComment.getId();
        Long parentId = testComment.getId();

        commentService.deleteAsAdmin(replyId);

        Comment updatedParent = commentRepository.findById(parentId).orElseThrow();

        assertFalse(commentRepository.existsById(replyId));
        assertTrue(updatedParent.getReplies().stream().noneMatch(reply -> reply.getId().equals(replyId)));
    }

    @Test
    public void givenNonExistingComment_whenDeleteAsAdmin_thenThrowsNotFoundExceptionAndExistingCommentsRemain() {
        assertThrows(
            NotFoundException.class,
            () -> commentService.deleteAsAdmin(-1L)
        );

        assertTrue(commentRepository.existsById(testComment.getId()));
    }
}
