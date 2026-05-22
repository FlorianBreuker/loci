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
            () -> assertEquals(DEFAULT_USER_USERNAME, result.author()),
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
        assertEquals(0, commentRepository.count());
    }
    //Delete Test
    @Test
    public void givenOwnComment_whenDelete_thenCommentIsDeleted() {
        Comment comment = new Comment();
        comment.setContent(TEST_COMMENT_CONTENT);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setAuthor(testUser);
        testPost.addComment(comment);
        comment = commentRepository.save(comment);

        commentService.delete(testUser.getUsername(), comment.getId());

        assertFalse(commentRepository.existsById(comment.getId()));
    }


    @Test
    public void givenNonExistingComment_whenDelete_thenThrowsNotFoundException() {
        long nonExistingCommentId = -1L;

        assertThrows(
            NotFoundException.class,
            () -> commentService.delete(testUser.getUsername(), nonExistingCommentId)
        );
    }
    //Get Test
    @Test
    public void givenCommentWithReply_whenGetCommentReplies_thenRepliesReturned() throws Exception {
        Comment parentComment = new Comment();
        parentComment.setContent(TEST_TOP_COMMENT_CONTENT);
        parentComment.setCreatedAt(LocalDateTime.now().minusMinutes(1));
        parentComment.setAuthor(testUser);
        testPost.addComment(parentComment);
        parentComment = commentRepository.save(parentComment);

        Comment replyComment = new Comment();
        replyComment.setContent(TEST_REPLY_COMMENT_CONTENT);
        replyComment.setCreatedAt(LocalDateTime.now());
        replyComment.setAuthor(testUser);
        parentComment.addReply(replyComment);
        Comment savedReplyComment = commentRepository.save(replyComment);

        List<CommentThreadDto> result =
            commentService.getCommentReplies(parentComment.getId(), null);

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
}
