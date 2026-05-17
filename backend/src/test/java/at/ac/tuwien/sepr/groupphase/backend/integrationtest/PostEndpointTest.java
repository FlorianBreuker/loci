package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbData;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbImage;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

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
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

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
}