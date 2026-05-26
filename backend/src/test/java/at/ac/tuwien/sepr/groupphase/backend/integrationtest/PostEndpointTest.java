package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CommentThreadDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbData;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbImage;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

// Created with AI-Support
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PostEndpointTest implements TestData {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ApplicationUserRepository userRepository;

    @MockitoBean
    private ImgBbRepository imgBbRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private CommentRepository commentRepository;

    /**
     * Helper method to create a post using the existing POST endpoint.
     *
     * @return the ID of the newly created post
     */
    private Long createPost() throws Exception {
        MockMultipartFile imageFile = new MockMultipartFile("image", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "dummy_image_bytes".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(multipart(POST_BASE_URI)
                .file(imageFile)
                .param("content", TEST_POST_CONTENT)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andReturn();

        PostSummaryDto responseDto = jsonMapper.readValue(mvcResult.getResponse().getContentAsString(), PostSummaryDto.class);
        return responseDto.id();
    }

    @BeforeEach
    public void setup() {
        postRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.flush();

        ApplicationUser testUser = new ApplicationUser();
        testUser.setEmail(DEFAULT_USER_EMAIL);
        testUser.setUsername(DEFAULT_USER_USERNAME);
        testUser.setDisplayName(DEFAULT_USER_USERNAME);
        testUser.setPassword("password123");
        testUser.setMemberSince(LocalDateTime.now());
        userRepository.save(testUser);

        ImgBbImage mockThumb = new ImgBbImage("thumb.jpg", "thumb", "image/jpeg", "jpg", "http://imgbb.com/thumb.jpg");
        ImgBbImage mockImage = new ImgBbImage("image.jpg", "image", "image/jpeg", "jpg", "http://imgbb.com/image.jpg");
        ImgBbImage mockMedium = new ImgBbImage("medium.jpg", "medium", "image/jpeg", "jpg", "http://imgbb.com/medium.jpg");
        ImgBbData mockData = new ImgBbData("id1", "title", "url", "http://imgbb.com/image.jpg", "display", "800", "600", "123", "0", "0", mockImage, mockThumb, mockMedium, "delete_url");
        Mockito.when(imgBbRepository.save(any())).thenReturn(new ImgBbResponse(mockData, true, 200));
    }

    @Test
    public void givenValidMultipartRequest_whenPost_then201AndPostSummaryReturned() throws Exception {
        MockMultipartFile imageFile = new MockMultipartFile("image", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "dummy_image_bytes".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(multipart(POST_BASE_URI)
                .file(imageFile)
                .param("content", TEST_POST_CONTENT)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.CREATED.value(), response.getStatus());

        PostSummaryDto responseDto = jsonMapper.readValue(response.getContentAsString(), PostSummaryDto.class);
        assertAll(
            () -> assertNotNull(responseDto.id()),
            () -> assertEquals(TEST_POST_CONTENT, responseDto.content()),
            () -> assertEquals("http://imgbb.com/medium.jpg", responseDto.imageUrl())
        );
    }

    @Test
    public void givenRequestMissingImage_whenPost_then400() throws Exception {
        MvcResult mvcResult = this.mockMvc.perform(multipart(POST_BASE_URI)
                .param("content", TEST_POST_CONTENT)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }

    @Test
    public void givenFollowedUserWithTwoPosts_whenGetFeed_thenSortedByRecency() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        ApplicationUser author = createUser("author", "Author", "author@loci.com");

        userRepository.save(author);
        viewer.addFollowing(author);
        userRepository.save(viewer);

        postRepository.save(createPost(author, "older", OffsetDateTime.now().minusHours(4)));
        postRepository.save(createPost(author, "newer", OffsetDateTime.now().minusHours(1)));

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        JsonNode content = payload.get("content");
        assertEquals(2, content.size());
        assertEquals("newer", content.get(0).get("content").asText());
        assertEquals("older", content.get(1).get("content").asText());
    }

    @Test
    public void givenFollowedAndNonFollowedAuthors_whenGetFeed_thenOnlyFollowedPostsAreReturned() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        ApplicationUser followedAuthor = createUser("followed", "Followed Author", "followed@loci.com");
        ApplicationUser nonFollowedAuthor = createUser("other", "Other Author", "other@loci.com");

        userRepository.save(followedAuthor);
        userRepository.save(nonFollowedAuthor);
        viewer.addFollowing(followedAuthor);
        userRepository.save(viewer);

        postRepository.save(createPost(followedAuthor, "included-1", OffsetDateTime.now().minusHours(3)));
        postRepository.save(createPost(followedAuthor, "included-2", OffsetDateTime.now().minusHours(1)));
        postRepository.save(createPost(nonFollowedAuthor, "excluded", OffsetDateTime.now().minusHours(2)));

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        JsonNode content = payload.get("content");
        assertEquals(2, content.size());
        for (JsonNode node : content) {
            assertEquals("followed", node.get("authorUsername").asText());
            assertTrue(node.get("content").asText().startsWith("included"));
        }
    }

    @Test
    public void givenFeedWithMultiplePosts_whenGetFeedWithPageAndSize_thenReturnsRequestedSlice() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        ApplicationUser author = createUser("author", "Author", "author@loci.com");

        userRepository.save(author);
        viewer.addFollowing(author);
        userRepository.save(viewer);

        postRepository.save(createPost(author, "post-3", OffsetDateTime.now().minusHours(3)));
        postRepository.save(createPost(author, "post-2", OffsetDateTime.now().minusHours(2)));
        postRepository.save(createPost(author, "post-1", OffsetDateTime.now().minusHours(1)));

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed?page=1&size=1")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        JsonNode content = payload.get("content");
        assertEquals(1, content.size());
        assertEquals("post-2", content.get(0).get("content").asText());
        assertTrue(!payload.get("last").asBoolean());
    }

    @Test
    public void givenUserWithNoFollowing_whenGetFeed_thenReturnsEmptyList() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        userRepository.save(viewer);

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        assertEquals(0, payload.get("content").size());
    }

    @Test
    public void givenFollowedUserWithoutPostsAndAnotherWithPosts_whenGetFeed_thenOnlyExistingPostsReturned() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        ApplicationUser silentAuthor = createUser("silent", "Silent Author", "silent@loci.com");
        ApplicationUser activeAuthor = createUser("active", "Active Author", "active@loci.com");

        userRepository.save(silentAuthor);
        userRepository.save(activeAuthor);
        viewer.addFollowing(silentAuthor);
        viewer.addFollowing(activeAuthor);
        userRepository.save(viewer);

        postRepository.save(createPost(activeAuthor, "active-post", OffsetDateTime.now().minusMinutes(10)));

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        JsonNode content = payload.get("content");
        assertEquals(1, content.size());
        assertEquals("active-post", content.get(0).get("content").asText());
        assertEquals("active", content.get(0).get("authorUsername").asText());
    }

    @Test
    public void givenFollowingOnlyUsersWithoutPosts_whenGetFeed_thenReturnsEmptySlice() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        ApplicationUser silentAuthor = createUser("silent", "Silent Author", "silent@loci.com");

        userRepository.save(silentAuthor);
        viewer.addFollowing(silentAuthor);
        userRepository.save(viewer);

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        JsonNode content = payload.get("content");
        assertEquals(0, content.size());
        assertTrue(payload.get("last").asBoolean());
    }

    @Test
    public void givenPageAfterLastSlice_whenGetFeed_thenReturnsEmptyContentAndLastTrue() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        ApplicationUser author = createUser("author", "Author", "author@loci.com");

        userRepository.save(author);
        viewer.addFollowing(author);
        userRepository.save(viewer);

        postRepository.save(createPost(author, "post-1", OffsetDateTime.now().minusMinutes(1)));

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed?page=5&size=10")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.OK.value(), response.getStatus());

        JsonNode payload = objectMapper.readTree(response.getContentAsString());
        JsonNode content = payload.get("content");
        assertEquals(0, content.size());
        assertTrue(payload.get("last").asBoolean());
    }

    @Test
    public void givenNoJwt_whenGetFeed_thenAccessDenied() throws Exception {
        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed"))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertTrue(response.getStatus() == HttpStatus.UNAUTHORIZED.value()
            || response.getStatus() == HttpStatus.FORBIDDEN.value());
    }

    @Test
    public void givenInvalidFeedPagination_whenGetFeed_then400() throws Exception {
        ApplicationUser viewer = createUser("viewer", "Viewer", "viewer@loci.com");
        userRepository.save(viewer);

        MvcResult mvcResult = this.mockMvc.perform(get(POST_BASE_URI + "/feed?page=-1&size=0")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("viewer", USER_ROLES)))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }

    @Test
    @Transactional
    public void givenValidEditRequest_whenEdit_then204() throws Exception {
        Long postId = createPost();

        String patchJson = """
            {
                "content": "This is the updated content"
            }
            """;

        MvcResult mvcResult = mockMvc.perform(patch(POST_BASE_URI + "/" + postId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());

        Post updatedPost = postRepository.findById(postId).orElseThrow();

        List<String> existingTags = new ArrayList<>();
        if (updatedPost.getPostTags() != null) {
            existingTags = updatedPost.getPostTags().stream()
                .map(postTag -> postTag.getTag().getName())
                .toList();
        }

        assertEquals("This is the updated content", updatedPost.getContent());

        assertTrue(existingTags.isEmpty());
    }

    @Test
    @Transactional
    public void givenValidRequestWithNewTagsInCaption_whenEdit_then204WithNewTags() throws Exception {
        Long postId = createPost();

        String patchJson = """
            {
                "content": "This is the updated content #fortnite ~ludesch"
            }
            """;

        MvcResult mvcResult = mockMvc.perform(patch(POST_BASE_URI + "/" + postId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());

        Post updatedPost = postRepository.findById(postId).orElseThrow();
        List<String> existingTags = new ArrayList<>();
        if (updatedPost.getPostTags() != null) {
            existingTags = updatedPost.getPostTags().stream()
                .map(postTag -> postTag.getTag().getName())
                .toList();
        }

        assertEquals("This is the updated content #fortnite ~ludesch", updatedPost.getContent());
        assertEquals(2, existingTags.size());
        assertTrue(existingTags.contains("fortnite") && existingTags.contains("ludesch"));
    }

    @Test
    public void givenInvalidLatitude_whenEdit_thenValidationFails() throws Exception {
        Long postId = createPost();

        String patchJson = """
            {
                "latitude": 190.5
            }
            """;

        MvcResult mvcResult = mockMvc.perform(patch(POST_BASE_URI + "/" + postId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Latitude must be between -180 and 180"));
    }

    @Test
    public void givenFutureImageCreatedAt_whenEdit_thenValidationFails() throws Exception {
        Long postId = createPost();

        String patchJson = """
            {
                "imageCreatedAt": "2099-12-31T23:59:59Z"
            }
            """;

        MvcResult mvcResult = mockMvc.perform(patch(POST_BASE_URI + "/" + postId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Image could not be taken in the future"));
    }

    @Test
    public void givenUnauthorizedUser_whenEdit_thenAccessDenied() throws Exception {
        Long postId = createPost();

        ApplicationUser secondUser = new ApplicationUser();
        secondUser.setEmail("otheruser@example.com");
        secondUser.setUsername("other_user");
        secondUser.setDisplayName("Other User");
        secondUser.setPassword("password");
        secondUser.setMemberSince(LocalDateTime.now());
        userRepository.save(secondUser);

        String patchJson = """
            {
                "content": "unauthorized edit"
            }
            """;

        MvcResult mvcResult = mockMvc.perform(patch(POST_BASE_URI + "/" + postId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("other_user", USER_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());

        Post unchangedPost = postRepository.findById(postId).orElseThrow();
        assertNotEquals("unauthorized edit", unchangedPost.getContent());
    }

    @Test
    public void givenNonExistentPostId_whenEdit_thenNotFound() throws Exception {
        String patchJson = """
            {
                "content": "Does not matter"
            }
            """;

        MvcResult mvcResult = mockMvc.perform(patch(POST_BASE_URI + "/999999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(patchJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
    }
    //Get comments of post
    @Test
    public void givenPostWithComment_whenGetCommentsByPost_then200AndCommentsReturned() throws Exception {
        ApplicationUser testUser = userRepository
            .findByUsernameIgnoreCase(DEFAULT_USER_USERNAME)
            .orElseThrow();

        Post post = new Post();
        post.setContent(TEST_POST_CONTENT);
        post.setCreatedAt(OffsetDateTime.now());
        post.setAuthor(testUser);
        Post testPost = postRepository.save(post);

        Comment comment = new Comment();
        comment.setContent(TEST_TOP_COMMENT_CONTENT);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setAuthor(testUser);
        testPost.addComment(comment);

        Comment savedComment = commentRepository.save(comment);
        Long savedCommentId = savedComment.getId();

        MvcResult mvcResult = mockMvc.perform(
                get(POST_BASE_URI + "/" + testPost.getId() + "/comments"))
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());

        CommentThreadDto[] responseDto =
            jsonMapper.readValue(response.getContentAsString(), CommentThreadDto[].class);

        assertEquals(1, responseDto.length);
        assertEquals(savedCommentId, responseDto[0].id());
        assertEquals(TEST_TOP_COMMENT_CONTENT, responseDto[0].content());
        assertEquals(DEFAULT_USER_USERNAME, responseDto[0].authorUsername());
        assertEquals(testPost.getId(), responseDto[0].postId());
        assertTrue(responseDto[0].replies().isEmpty());
    }

    @Test
    public void givenNonExistingPost_whenGetCommentsByPost_then404() throws Exception {
        long nonExistingPostId = -1L;

        MvcResult mvcResult = mockMvc.perform(
                get(POST_BASE_URI + "/" + nonExistingPostId + "/comments"))
            .andReturn();

        assertEquals(HttpStatus.NOT_FOUND.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    public void givenExistingPost_whenDeleteByAuthor_then204AndPostRemoved() throws Exception {
        Long postId = createPost();

        MvcResult mvcResult = mockMvc.perform(delete(POST_BASE_URI + "/" + postId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), mvcResult.getResponse().getStatus());
        assertTrue(postRepository.findById(postId).isEmpty());
    }

    @Test
    public void givenNonExistentPost_whenDelete_then404() throws Exception {
        MvcResult mvcResult = mockMvc.perform(delete(POST_BASE_URI + "/999999")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.NOT_FOUND.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    public void givenExistingPost_whenDeleteByDifferentUser_then403AndPostUntouched() throws Exception {
        ApplicationUser otherUser = new ApplicationUser();
        otherUser.setEmail("other@example.com");
        otherUser.setUsername("other_user");
        otherUser.setDisplayName("Other User");
        otherUser.setPassword("password");
        otherUser.setMemberSince(LocalDateTime.now());
        userRepository.save(otherUser);

        Long postId = createPost();

        MvcResult mvcResult = mockMvc.perform(delete(POST_BASE_URI + "/" + postId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("other_user", USER_ROLES)))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
        assertTrue(postRepository.findById(postId).isPresent());
    }

    @Test
    public void givenNoAuthToken_whenDelete_then403() throws Exception {
        Long postId = createPost();

        MvcResult mvcResult = mockMvc.perform(delete(POST_BASE_URI + "/" + postId))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
        assertTrue(postRepository.findById(postId).isPresent());
    }

    @Test
    public void givenAdminRole_whenDeleteAsAdmin_then204AndPostRemoved() throws Exception {
        Long postId = createPost();

        MvcResult mvcResult = mockMvc.perform(delete(POST_BASE_URI + "/admin/" + postId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, ADMIN_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), mvcResult.getResponse().getStatus());
        assertTrue(postRepository.findById(postId).isEmpty());
    }

    @Test
    public void givenUserRole_whenDeleteAsAdmin_then403AndPostUntouched() throws Exception {
        Long postId = createPost();

        MvcResult mvcResult = mockMvc.perform(delete(POST_BASE_URI + "/admin/" + postId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES)))
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
        assertFalse(postRepository.findById(postId).isEmpty());
    }




    private ApplicationUser createUser(String username, String displayName, String email) {
        ApplicationUser user = new ApplicationUser();
        user.setUsername(username);
        user.setDisplayName(displayName);
        user.setEmail(email);
        user.setPassword("password123");
        user.setMemberSince(LocalDateTime.now());
        return user;
    }

    private Post createPost(ApplicationUser author, String content, OffsetDateTime createdAt) {
        Post post = new Post();
        post.setAuthor(author);
        post.setContent(content);
        post.setCreatedAt(createdAt);

        Image image = new Image();
        image.setImageUrl("https://img/" + content + ".jpg");
        image.setThumbUrl("https://img/" + content + "-thumb.jpg");
        image.setMediumUrl("https://img/" + content + "-medium.jpg");
        image.setCreatedAt(createdAt);
        image.setPost(post);
        post.setImage(image);

        return post;
    }


}
