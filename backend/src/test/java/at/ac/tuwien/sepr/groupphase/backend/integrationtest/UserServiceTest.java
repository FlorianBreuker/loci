package at.ac.tuwien.sepr.groupphase.backend.integrationtest;


import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserServiceTest implements TestData {

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private ImgBbRepository imgBbRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationUserRepository userRepository;

    private ApplicationUser testUser;
    private ApplicationUser secondUser;
    private Post testPost;
    private Post secondPost;
    private Comment testComment;
    private Comment secondComment;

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
        testUser.setIsAdmin(false);
        testUser.setIsBanned(false);
        testUser = userRepository.save(testUser);

        secondUser = new ApplicationUser();
        secondUser.setEmail("ban@email.com");
        secondUser.setUsername("ban");
        secondUser.setDisplayName("ban");
        secondUser.setPassword("password123");
        secondUser.setIsAdmin(false);
        secondUser.setIsBanned(false);
        secondUser.setMemberSince(LocalDateTime.now());
        secondUser = userRepository.save(secondUser);

        Post post = new Post();
        post.setContent(TEST_POST_CONTENT);
        post.setCreatedAt(OffsetDateTime.now());
        post.setAuthor(testUser);
        testPost = postRepository.save(post);

        post = new Post();
        post.setContent(TEST_POST_CONTENT);
        post.setCreatedAt(OffsetDateTime.now());
        post.setAuthor(secondUser);
        secondPost = postRepository.save(post);

        testComment = new Comment();
        testComment.setContent(TEST_COMMENT_CONTENT);
        testComment.setCreatedAt(OffsetDateTime.now().toLocalDateTime());
        testComment.setAuthor(testUser);
        testComment.setPost(testPost);
        commentRepository.save(testComment);

        secondComment = new Comment();
        secondComment.setContent(TEST_TOP_COMMENT_CONTENT);
        secondComment.setCreatedAt(OffsetDateTime.now().toLocalDateTime());
        secondComment.setAuthor(secondUser);
        secondComment.setPost(secondPost);
        commentRepository.save(secondComment);
    }

    @Test
    public void givenUserAndOtherUserWithPostsAndComments_whenBanUser_thenOnlyBannedUsersContentIsDeleted() throws Exception {

        secondComment.setPost(secondPost);
        commentRepository.save(secondComment);

        userService.setBanOfUser(testUser.getUsername(), true);

        ApplicationUser bannedUser = userRepository.findByUsernameIgnoreCase(testUser.getUsername()).orElseThrow();
        assertTrue(bannedUser.getIsBanned());

        assertTrue(postRepository.findById(testPost.getId()).isEmpty());
        assertTrue(commentRepository.findById(testComment.getId()).isEmpty());


        assertTrue(postRepository.findById(secondPost.getId()).isPresent());
        assertTrue(commentRepository.findById(secondComment.getId()).isPresent());
    }
    @Test
    public void givenAdminUserWithPostsAndComments_whenBanUser_thenThrowsConflictAndContentIsUnchanged() {
        testUser.setIsAdmin(true);
        testUser = userRepository.save(testUser);
        testComment.setPost(secondPost);
        testComment = commentRepository.save(testComment);

        assertThrows(
            ConflictException.class,
            () -> userService.setBanOfUser(testUser.getUsername(), true)
        );

        ApplicationUser unchangedAdmin = userRepository.findByUsernameIgnoreCase(testUser.getUsername()).orElseThrow();

        assertFalse(unchangedAdmin.getIsBanned());
        assertTrue(postRepository.findById(testPost.getId()).isPresent());
        assertTrue(commentRepository.findById(testComment.getId()).isPresent());
        assertEquals(2, postRepository.findAll().size());
        assertEquals(2, commentRepository.findAll().size());
    }
}
