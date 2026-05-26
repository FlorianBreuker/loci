package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LikeStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbData;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbImage;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PostService;
import jakarta.persistence.EntityManager;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

// Created with AI-support
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class PostServiceTest implements TestData {

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ApplicationUserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @MockitoBean
    private ImgBbRepository imgBbRepository;

    private PostCreateDto postCreateDto;
    private ApplicationUser testUser;

    // Created with AI-support
    @BeforeEach
    public void setup() {
        transactionTemplate.execute(status -> {
            entityManager.createNativeQuery("DELETE FROM user_likes_post").executeUpdate();
            return null;
        });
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

        MockMultipartFile mockFile = new MockMultipartFile("image", "test.jpg", "image/jpeg", "image_data".getBytes());
        postCreateDto = new PostCreateDto(
            TEST_POST_CONTENT, null, null, null, null, null, null, null, null, null, LocalDateTime.now(), mockFile
        );

        ImgBbImage mockThumb = new ImgBbImage("thumb.jpg", "thumb", "image/jpeg", "jpg", "http://imgbb.com/thumb.jpg");
        ImgBbImage mockImage = new ImgBbImage("image.jpg", "image", "image/jpeg", "jpg", "http://imgbb.com/image.jpg");
        ImgBbImage mockMedium = new ImgBbImage("medium.jpg", "medium", "image/jpeg", "jpg", "http://imgbb.com/medium.jpg");
        ImgBbData mockData = new ImgBbData("id1", "title", "url", "http://imgbb.com/image.jpg", "display", "800", "600", "123", "0", "0", mockImage, mockThumb, mockMedium, "delete_url");
        Mockito.when(imgBbRepository.save(any())).thenReturn(new ImgBbResponse(mockData, true, 200));
    }

    @Test
    public void givenValidDtoAndUser_whenCreatePost_thenPostIsSavedAndSummaryReturned() throws ValidationException {
        PostSummaryDto result = postService.createPost(postCreateDto, testUser.getUsername());

        assertAll(
            () -> assertNotNull(result.id()),
            () -> assertEquals(TEST_POST_CONTENT, result.content()),
            () -> assertEquals("http://imgbb.com/medium.jpg", result.imageUrl())
        );

        Post savedPost = postRepository.findById(result.id()).orElseThrow();
        assertEquals(TEST_POST_CONTENT, savedPost.getContent());
        assertEquals(testUser.getId(), savedPost.getAuthor().getId());
    }

    @Test
    public void givenNonExistentUser_whenCreatePost_thenThrowsRuntimeException() {
        assertThrows(RuntimeException.class, () -> postService.createPost(postCreateDto, "notfound@email.com"));
    }

    @Test
    public void givenExistingPost_whenDeleteByAuthor_thenPostIsRemoved() throws ValidationException, AccessDeniedException {
        PostSummaryDto created = postService.createPost(postCreateDto, testUser.getUsername());

        postService.deletePost(created.id(), testUser.getUsername());

        assertTrue(postRepository.findById(created.id()).isEmpty());
    }

    @Test
    public void givenNonExistentPost_whenDelete_thenThrowsNotFoundException() {
        assertThrows(NotFoundException.class, () -> postService.deletePost(999999L, testUser.getUsername()));
    }

    @Test
    public void givenExistingPost_whenDeleteByWrongUser_thenThrowsAccessDeniedException() throws ValidationException {
        PostSummaryDto created = postService.createPost(postCreateDto, testUser.getUsername());

        assertThrows(AccessDeniedException.class, () -> postService.deletePost(created.id(), "some_other_user"));

        assertTrue(postRepository.findById(created.id()).isPresent());
    }

    @Test
    public void givenImageLargerThan32Mb_whenCreatePost_thenThrowsValidationException() {
        byte[] largeImageData = new byte[33 * 1024 * 1024];
        MockMultipartFile largeMockFile = new MockMultipartFile(
            "image",
            "huge_image.jpg",
            "image/jpeg",
            largeImageData
        );

        PostCreateDto invalidDto = new PostCreateDto(
            TEST_POST_CONTENT, null, null, null, null, null, null, null, null, null, LocalDateTime.now(), largeMockFile
        );

        ValidationException exception = assertThrows(ValidationException.class,
            () -> postService.createPost(invalidDto, testUser.getUsername())
        );

        assertTrue(exception.getMessage().contains("Validation of post for create failed"));

        boolean containsSizeError = exception.errors().stream()
            .anyMatch(error -> error.contains("Image size exceeds limit of 32 MB."));
        assertTrue(containsSizeError, "Expected validation error about image size was not found");
    }

    @Test
    public void givenFullyPopulatedDto_whenCreatePost_thenAllFieldsAreSavedToDatabase() throws ValidationException {
        MockMultipartFile mockFile = new MockMultipartFile("image", "landscape.jpg", "image/jpeg", "image_data".getBytes());
        PostCreateDto fullyLoadedDto = new PostCreateDto(
            TEST_POST_CONTENT,
            TEST_POST_ADVERTISER,
            TEST_LONGITUDE,
            TEST_LATITUDE,
            TEST_ISO,
            TEST_SHUTTER_SPEED,
            TEST_APERTURE,
            TEST_FOCAL_LENGTH,
            TEST_CAMERA,
            TEST_LOCATION_ACCURACY,
            LocalDateTime.now(),
            mockFile
        );

        PostSummaryDto result = postService.createPost(fullyLoadedDto, DEFAULT_USER_USERNAME);

        Post savedPost = postRepository.findById(result.id()).orElseThrow();

        assertAll(
            () -> assertEquals(TEST_POST_CONTENT, savedPost.getContent()),
            () -> assertEquals(TEST_POST_ADVERTISER, savedPost.getAdvertiser())
        );
        assertAll(
            () -> assertEquals(TEST_LONGITUDE, savedPost.getImage().getLongitude()),
            () -> assertEquals(TEST_LATITUDE, savedPost.getImage().getLatitude()),
            () -> assertEquals(TEST_ISO, savedPost.getImage().getIso()),
            () -> assertEquals(TEST_SHUTTER_SPEED, savedPost.getImage().getShutterSpeed()),
            () -> assertEquals(TEST_APERTURE, savedPost.getImage().getAperture()),
            () -> assertEquals(TEST_FOCAL_LENGTH, savedPost.getImage().getFocalLength()),
            () -> assertEquals(TEST_CAMERA, savedPost.getImage().getCamera()),
            () -> assertEquals(TEST_LOCATION_ACCURACY, savedPost.getImage().getLocationAccuracy())
        );
    }

    @Test
    public void givenExistingPost_whenToggleLike_thenLikeCountIncreasesAndStatusReflectsLike() throws ValidationException, NotFoundException {
        PostSummaryDto created = postService.createPost(postCreateDto, testUser.getUsername());

        LikeStatusDto status = postService.toggleLike(created.id(), testUser.getUsername());

        assertAll(
            () -> assertEquals(1, status.likeCount()),
            () -> assertTrue(status.likedByCurrentUser())
        );
    }

    @Test
    public void givenAlreadyLikedPost_whenToggleLikeAgain_thenLikeIsRemovedAndCountDecreases() throws ValidationException, NotFoundException {
        PostSummaryDto created = postService.createPost(postCreateDto, testUser.getUsername());

        postService.toggleLike(created.id(), testUser.getUsername());
        LikeStatusDto status = postService.toggleLike(created.id(), testUser.getUsername());

        assertAll(
            () -> assertEquals(0, status.likeCount()),
            () -> assertFalse(status.likedByCurrentUser())
        );
    }

    @Test
    @Transactional
    public void givenPostWithTags_whenToggleLike_thenHiddenTagIsAddedToUser() throws ValidationException, NotFoundException {
        MockMultipartFile mockFile = new MockMultipartFile("image", "test.jpg", "image/jpeg", "image_data".getBytes());
        PostCreateDto dtoWithTag = new PostCreateDto(
            "Beautiful scenery #nature", null, null, null, null, null, null, null, null, null, LocalDateTime.now(), mockFile
        );
        PostSummaryDto createdPost = postService.createPost(dtoWithTag, testUser.getUsername());

        postService.toggleLike(createdPost.id(), testUser.getUsername());

        ApplicationUser updatedUser = userRepository.findByUsernameIgnoreCase(testUser.getUsername()).orElseThrow();

        assertFalse(updatedUser.getUserTags().isEmpty(), "User should have received hidden tags from the liked post");

        boolean hasHiddenNatureTag = updatedUser.getUserTags().stream()
            .anyMatch(ut -> ut.getHidden() && ut.getTag().getName().equals("nature") && ut.getCounter() == 1);

        assertTrue(hasHiddenNatureTag, "User should have a hidden 'nature' tag with counter = 1");
    }

    @Test
    @Transactional
    public void givenMultiplePostsWithSameTag_whenLiked_thenHiddenTagCounterIncreases() throws ValidationException, NotFoundException {
        MockMultipartFile mockFile = new MockMultipartFile("image", "test.jpg", "image/jpeg", "image_data".getBytes());
        PostCreateDto dto1 = new PostCreateDto("First post #gaming", null, null, null, null, null, null, null, null, null, LocalDateTime.now(), mockFile);
        PostCreateDto dto2 = new PostCreateDto("Second post #gaming", null, null, null, null, null, null, null, null, null, LocalDateTime.now(), mockFile);

        PostSummaryDto post1 = postService.createPost(dto1, testUser.getUsername());
        PostSummaryDto post2 = postService.createPost(dto2, testUser.getUsername());

        postService.toggleLike(post1.id(), testUser.getUsername());
        postService.toggleLike(post2.id(), testUser.getUsername());

        ApplicationUser updatedUser = userRepository.findByUsernameIgnoreCase(testUser.getUsername()).orElseThrow();

        boolean hasIncrementedTag = updatedUser.getUserTags().stream()
            .anyMatch(ut -> ut.getHidden() && ut.getTag().getName().equals("gaming") && ut.getCounter() == 2);

        assertTrue(hasIncrementedTag, "Hidden tag counter should increment to 2 after liking two posts with the same tag");
    }

    @Test
    public void givenExistingPost_whenDeletePostAsAdmin_thenPostIsRemoved() throws ValidationException {
        PostSummaryDto created = postService.createPost(postCreateDto, testUser.getUsername());

        postService.deletePostAsAdmin(created.id());

        assertTrue(postRepository.findById(created.id()).isEmpty());
    }

    @Test
    public void givenNonExistingPost_whenDeletePostAsAdmin_thenThrowsNotFoundExceptionAndExistingPostsRemain() throws ValidationException {
        PostSummaryDto existingPost = postService.createPost(postCreateDto, testUser.getUsername());
        Long existingPostId = existingPost.id();

        assertThrows(
            NotFoundException.class,
            () -> postService.deletePostAsAdmin(-1L)
        );

        assertTrue(postRepository.findById(existingPostId).isPresent());
    }
}