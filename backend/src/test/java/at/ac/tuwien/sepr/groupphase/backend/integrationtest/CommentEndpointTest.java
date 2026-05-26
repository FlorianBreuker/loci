package at.ac.tuwien.sepr.groupphase.backend.integrationtest;


import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;


import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class CommentEndpointTest implements TestData {

    private Post testPost;
    private ApplicationUser testUser;
    private Comment comment;
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ApplicationUserRepository userRepository;

    @MockitoBean
    private ImgBbRepository imgBbRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @BeforeEach
    public void setup() {
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.flush();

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

        comment = new Comment();
        comment.setContent(TEST_COMMENT_CONTENT);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setAuthor(testUser);
        testPost.addComment(comment);
        comment = commentRepository.save(comment);
    }

    @Test
    public void givenValidComment_whenCreate_then201AndCommentReturned() throws Exception {
        CommentCreateDto createDto = new CommentCreateDto(
            TEST_COMMENT_CONTENT,
            testPost.getId(),
            null
        );

        MvcResult mvcResult = this.mockMvc.perform(post(COMMENT_BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(createDto))
                .header(securityProperties.getAuthHeader(),
                    jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.CREATED.value(), response.getStatus());

        CommentDetailDto responseDto =
            jsonMapper.readValue(response.getContentAsString(), CommentDetailDto.class);

        assertAll(
            () -> assertNotNull(responseDto.id()),
            () -> assertEquals(TEST_COMMENT_CONTENT, responseDto.content()),
            () -> assertEquals(DEFAULT_USER_USERNAME, responseDto.authorUsername()),
            () -> assertEquals(testPost.getId(), responseDto.postId()),
            () -> assertNull(responseDto.parentId())
        );

        assertEquals(2, commentRepository.count());
    }

    @Test
    public void givenBlankContent_whenCreateComment_then400() throws Exception {
        CommentCreateDto createDto = new CommentCreateDto("", testPost.getId(), null);

        MvcResult mvcResult = mockMvc.perform(post(COMMENT_BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(createDto))
                .header(securityProperties.getAuthHeader(),
                    jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.BAD_REQUEST.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    public void givenValidCommentId_whenDelete_then204AndCommentDeleted() throws Exception {
        Comment comment = new Comment();
        comment.setContent(TEST_COMMENT_CONTENT);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setAuthor(testUser);
        testPost.addComment(comment);
        comment = commentRepository.save(comment);

        MvcResult mvcResult = mockMvc.perform(delete(COMMENT_BASE_URI + "/" + comment.getId())
                .header(securityProperties.getAuthHeader(),
                    jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), mvcResult.getResponse().getStatus());
        assertFalse(commentRepository.existsById(comment.getId()));
    }

    @Test
    public void givenCommentFromOtherUser_whenDeleteAsUnauthorizedUser_then403() throws Exception {
        ApplicationUser otherUser = new ApplicationUser();
        otherUser.setEmail("other@email.com");
        otherUser.setUsername("other");
        otherUser.setDisplayName("other");
        otherUser.setPassword("password123");
        otherUser.setMemberSince(LocalDateTime.now());
        otherUser = userRepository.save(otherUser);

        Post otherPost = new Post();
        otherPost.setContent(TEST_POST_CONTENT);
        otherPost.setCreatedAt(OffsetDateTime.now());
        otherPost.setAuthor(otherUser);
        otherPost = postRepository.save(otherPost);

        Comment comment = new Comment();
        comment.setContent(TEST_COMMENT_CONTENT);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setAuthor(otherUser);
        otherPost.addComment(comment);
        comment = commentRepository.save(comment);

        MvcResult mvcResult = mockMvc.perform(delete(COMMENT_BASE_URI + "/" + comment.getId())
                .header(securityProperties.getAuthHeader(),
                    jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
        assertTrue(commentRepository.existsById(comment.getId()));
    }

    @Test
    public void givenCommentWithReply_whenGetReplies_then200AndRepliesReturned() throws Exception {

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
        Comment finalReplyComment = commentRepository.save(replyComment);

        MvcResult mvcResult = mockMvc.perform(get(COMMENT_BASE_URI + "/" + parentComment.getId() + "/replies"))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());

        CommentThreadDto[] responseDto =
            jsonMapper.readValue(response.getContentAsString(), CommentThreadDto[].class);

        assertAll(
            () -> assertEquals(1, responseDto.length),
            () -> assertEquals(finalReplyComment.getId(), responseDto[0].id()),
            () -> assertEquals(TEST_REPLY_COMMENT_CONTENT, responseDto[0].content()),
            () -> assertEquals(DEFAULT_USER_USERNAME, responseDto[0].authorUsername()),
            () -> assertEquals(testPost.getId(), responseDto[0].postId())
        );
    }

    @Test
    public void givenNonExistingComment_whenGetReplies_then404() throws Exception {
        long nonExistingCommentId = -1L;

        MvcResult mvcResult = mockMvc.perform(
                get(COMMENT_BASE_URI + "/" + nonExistingCommentId + "/replies"))
            .andReturn();

        assertEquals(HttpStatus.NOT_FOUND.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    public void givenValidCommentIdAsAdmin_whenDeleteAsAdmin_then204AndCommentDeleted() throws Exception {
        MvcResult mvcResult = mockMvc.perform(delete(COMMENT_BASE_URI + "/admin/" + comment.getId())
                .header(securityProperties.getAuthHeader(),
                    jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, ADMIN_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), mvcResult.getResponse().getStatus());
        assertFalse(commentRepository.existsById(comment.getId()));
    }

    @Test
    public void givenValidCommentIdAsUser_whenDeleteAsAdmin_then403AndCommentDeleted() throws Exception {
        MvcResult mvcResult = mockMvc.perform(delete(COMMENT_BASE_URI + "/admin/" + comment.getId())
                .header(securityProperties.getAuthHeader(),
                    jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
        assertTrue(commentRepository.existsById(comment.getId()));
    }

}
