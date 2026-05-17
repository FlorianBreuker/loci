package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class MapEndpointTest implements TestData {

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

        ApplicationUser friendUser = new ApplicationUser();
        friendUser.setEmail("friend@email.com");
        friendUser.setUsername("friend");
        friendUser.setDisplayName("friend");
        friendUser.setPassword("password123");
        friendUser.setMemberSince(LocalDateTime.now());
        userRepository.save(friendUser);

        ApplicationUser testUser = new ApplicationUser();
        testUser.setEmail(DEFAULT_USER_EMAIL);
        testUser.setUsername(DEFAULT_USER_USERNAME);
        testUser.setDisplayName(DEFAULT_USER_USERNAME);
        testUser.setPassword("password123");
        testUser.setMemberSince(LocalDateTime.now());
        testUser.addFollowing(friendUser);
        userRepository.save(testUser);

        Image image = new Image();
        image.setThumbUrl("http://imgbb.com/thumb.jpg");
        image.setMediumUrl("http://imgbb.com/medium.jpg");
        image.setImageUrl("http://imgbb.com/image.jpg");
        image.setLatitude(41.11);
        image.setLongitude(11.11);

        Post post = new Post();
        post.setAuthor(friendUser);
        post.setContent("I have friends");
        post.setImage(image);
        post.setCreatedAt(OffsetDateTime.now());
        postRepository.save(post);
    }

    @Test
    public void givenUserWithFriends_whenFetchFriendsMap_then200AndPinsReturned() throws Exception {
        String fromDate = OffsetDateTime.now().minusDays(1).toString();
        String toDate = OffsetDateTime.now().plusDays(1).toString();

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .param("query", "")
                .param("from", fromDate)
                .param("to", toDate)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());

        List<MapPostPinDto> responsePins = jsonMapper.readValue(
            response.getContentAsString(),
            new TypeReference<>() {
            }
        );

        assertNotNull(responsePins);
        assertEquals(1, responsePins.size(), "Should find 1 post pin from followed friend");

        MapPostPinDto pin = responsePins.getFirst();
        assertEquals(11.11, pin.longitude());
    }

    @Test
    public void givenUserWithNoFriends_whenFetchFriendsMap_then200AndNoPinsReturned() throws Exception {
        String fromDate = OffsetDateTime.now().minusDays(1).toString();
        String toDate = OffsetDateTime.now().plusDays(1).toString();

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("friend", USER_ROLES))
                .param("query", "")
                .param("from", fromDate)
                .param("to", toDate)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());

        List<MapPostPinDto> responsePins = jsonMapper.readValue(
            response.getContentAsString(),
            new TypeReference<>() {
            }
        );

        assertNotNull(responsePins);
        assertEquals(0, responsePins.size(), "Should find no posts since the user doesn't follow anyone");
    }

    @Test
    public void givenQueryStringTooLong_whenFetchFriendsMap_then400ValidationError() throws Exception {
        String longQueryString = "a".repeat(256);
        String fromDate = OffsetDateTime.now().minusDays(1).toString();
        String toDate = OffsetDateTime.now().toString();

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .param("query", longQueryString)
                .param("from", fromDate)
                .param("to", toDate)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }

    @Test
    public void givenMissingFromDate_whenFetchFriendsMap_then400ValidationError() throws Exception {
        String toDate = OffsetDateTime.now().toString();

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .param("query", "valid-query")
                .param("to", toDate)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }

    @Test
    public void givenMissingToDate_whenFetchFriendsMap_then400ValidationError() throws Exception {
        String fromDate = OffsetDateTime.now().minusDays(1).toString();

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .param("query", "valid-query")
                .param("from", fromDate)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }

    @Test
    public void givenFromDateAfterToDate_whenFetchFriendsMap_then400ValidationError() throws Exception {
        String fromDate = OffsetDateTime.now().plusDays(1).toString();
        String toDate = OffsetDateTime.now().toString();

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .param("query", "valid-query")
                .param("from", fromDate)
                .param("to", toDate)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }

    @Test
    public void givenMultipleValidationErrors_whenFetchFriendsMap_then400ValidationError() throws Exception {
        String longQueryString = "a".repeat(256);

        MvcResult mvcResult = this.mockMvc.perform(MockMvcRequestBuilders.get(MAP_BASE_URI + "/friends")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER_USERNAME, USER_ROLES))
                .param("query", longQueryString)
                .accept(MediaType.APPLICATION_JSON)
            )
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }
}