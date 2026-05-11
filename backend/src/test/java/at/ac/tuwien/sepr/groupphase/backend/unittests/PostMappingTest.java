package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import at.ac.tuwien.sepr.groupphase.backend.service.mapper.PostMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class PostMappingTest implements TestData {

    @Autowired
    private PostMapper postMapper;

    private PostCreateDto postCreateDto;

    @BeforeEach
    public void setup() {
        MockMultipartFile mockFile = new MockMultipartFile("image", "test.jpg", "image/jpeg", "test data".getBytes());
        postCreateDto = new PostCreateDto(
            TEST_POST_CONTENT, TEST_POST_ADVERTISER,
            TEST_LONGITUDE, TEST_LATITUDE,
            TEST_ISO, TEST_SHUTTER_SPEED, TEST_APERTURE, TEST_FOCAL_LENGTH, TEST_CAMERA,
            LocationAccuracy.PRECISE, LocalDateTime.now(), mockFile
        );
    }

    // --- postCreateDtoToEntity ---

    @Test
    public void givenValidDto_whenMapToEntity_thenEntityHasProperties() {
        Post post = postMapper.postCreateDtoToEntity(postCreateDto);
        assertAll(
            () -> assertEquals(TEST_POST_CONTENT, post.getContent()),
            () -> assertEquals(TEST_POST_ADVERTISER, post.getAdvertiser()),
            () -> assertNotNull(post.getCreatedAt())
        );
    }

    @Test
    public void givenNullDto_whenMapToEntity_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> postMapper.postCreateDtoToEntity(null));
    }

    // --- postCreateDtoToImageEntity ---

    @Test
    public void givenValidDto_whenMapToImageEntity_thenImageHasExifProperties() {
        Image image = postMapper.postCreateDtoToImageEntity(postCreateDto);
        assertAll(
            () -> assertEquals(TEST_LONGITUDE, image.getLongitude()),
            () -> assertEquals(TEST_LATITUDE, image.getLatitude()),
            () -> assertEquals(TEST_ISO, image.getIso()),
            () -> assertEquals(TEST_SHUTTER_SPEED, image.getShutterSpeed()),
            () -> assertEquals(TEST_APERTURE, image.getAperture()),
            () -> assertEquals(TEST_FOCAL_LENGTH, image.getFocalLength()),
            () -> assertEquals(TEST_CAMERA, image.getCamera()),
            () -> assertEquals(LocationAccuracy.PRECISE, image.getLocationAccuracy()),
            () -> assertNotNull(image.getCreatedAt())
        );
    }

    @Test
    public void givenNullDto_whenMapToImageEntity_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> postMapper.postCreateDtoToImageEntity(null));
    }
}