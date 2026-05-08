package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserPasswordChangeDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

// Created with AI-support
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class UserEndpointTest implements TestData {

    private static final String USERS_BASE_URI = BASE_URI + "/users";
    private static final String AUTH_BASE_URI = BASE_URI + "/authentication";
    private static final String USERNAME = "us6_user";
    private static final String EMAIL = "us6@loci.com";
    private static final String SECOND_USERNAME = "second_user";
    private static final String SECOND_EMAIL = "second@loci.com";
    private static final String CURRENT_PASSWORD = "password123";
    private static final String NEW_PASSWORD = "newPassword123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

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

    @BeforeEach
    public void beforeEach() {
        applicationUserRepository.deleteAll();

        ApplicationUser user = new ApplicationUser();
        user.setUsername(USERNAME);
        user.setDisplayName(USERNAME);
        user.setEmail(EMAIL);
        user.setPassword(passwordEncoder.encode(CURRENT_PASSWORD));
        user.setIsAdmin(false);
        user.setIsBanned(false);
        user.setMemberSince(LocalDateTime.now());
        applicationUserRepository.save(user);

        ApplicationUser secondUser = new ApplicationUser();
        secondUser.setUsername(SECOND_USERNAME);
        secondUser.setDisplayName(SECOND_USERNAME);
        secondUser.setEmail(SECOND_EMAIL);
        secondUser.setPassword(passwordEncoder.encode(CURRENT_PASSWORD));
        secondUser.setIsAdmin(false);
        secondUser.setIsBanned(false);
        secondUser.setMemberSince(LocalDateTime.now());
        applicationUserRepository.save(secondUser);
    }

    @Test
    public void givenValidCurrentPassword_whenChangePassword_then204AndPasswordUpdated() throws Exception {
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, NEW_PASSWORD);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser updatedUser = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatus());
        assertTrue(passwordEncoder.matches(NEW_PASSWORD, updatedUser.getPassword()));
        assertFalse(passwordEncoder.matches(CURRENT_PASSWORD, updatedUser.getPassword()));
    }

    @Test
    public void givenWrongCurrentPassword_whenChangePassword_then400AndPasswordUnchanged() throws Exception {
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto("wrongPassword123", NEW_PASSWORD);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser user = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Validation of user password change failed"));
        assertTrue(response.getContentAsString().contains("Current password is incorrect"));
        assertTrue(passwordEncoder.matches(CURRENT_PASSWORD, user.getPassword()));
    }

    @Test
    public void givenNoAuthentication_whenChangePassword_then403() throws Exception {
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, NEW_PASSWORD);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
    }

    @Test
    public void givenInvalidAuthenticationToken_whenChangePassword_then401() throws Exception {
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, NEW_PASSWORD);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), "Bearer invalid.jwt.token"))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
    }

    @Test
    public void givenSameCurrentAndNewPassword_whenChangePassword_then400AndPasswordUnchanged() throws Exception {
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, CURRENT_PASSWORD);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser user = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Validation of user password change failed"));
        assertTrue(response.getContentAsString().contains("New password must be different from current password"));
        assertTrue(passwordEncoder.matches(CURRENT_PASSWORD, user.getPassword()));
    }

    @Test
    public void givenTooShortNewPassword_whenChangePassword_then400AndPasswordUnchanged() throws Exception {
        String body = """
            {"currentPassword":"password123","newPassword":"short"}
            """;

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser user = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(passwordEncoder.matches(CURRENT_PASSWORD, user.getPassword()));
    }

    @Test
    public void givenEmptyNewPassword_whenChangePassword_then400AndPasswordUnchanged() throws Exception {
        String body = """
            {"currentPassword":"password123","newPassword":""}
            """;

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser user = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(passwordEncoder.matches(CURRENT_PASSWORD, user.getPassword()));
    }

    @Test
    public void givenNullNewPassword_whenChangePassword_then400AndPasswordUnchanged() throws Exception {
        String body = """
            {"currentPassword":"password123","newPassword":null}
            """;

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser user = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertTrue(passwordEncoder.matches(CURRENT_PASSWORD, user.getPassword()));
    }

    @Test
    public void givenSpecialCharactersNewPassword_whenChangePassword_then204AndPasswordUpdated() throws Exception {
        String specialPassword = "N3w!@#$%^&*()_+-=[]{}";
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, specialPassword);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        MvcResult mvcResult = this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser updatedUser = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatus());
        assertTrue(passwordEncoder.matches(specialPassword, updatedUser.getPassword()));
    }

    @Test
    public void givenPasswordChanged_whenLoginWithOldAndNewPassword_thenOldFailsAndNewSucceeds() throws Exception {
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, NEW_PASSWORD);
        String passwordChangeBody = jsonMapper.writeValueAsString(passwordChangeDto);

        this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(passwordChangeBody)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();

        UserLoginDto oldLogin = new UserLoginDto();
        oldLogin.setEmail(EMAIL);
        oldLogin.setPassword(CURRENT_PASSWORD);
        MvcResult oldLoginResult = this.mockMvc.perform(post(AUTH_BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(oldLogin)))
            .andDo(print())
            .andReturn();

        UserLoginDto newLogin = new UserLoginDto();
        newLogin.setEmail(EMAIL);
        newLogin.setPassword(NEW_PASSWORD);
        MvcResult newLoginResult = this.mockMvc.perform(post(AUTH_BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(newLogin)))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), oldLoginResult.getResponse().getStatus());
        assertEquals(HttpStatus.OK.value(), newLoginResult.getResponse().getStatus());
    }

    @Test
    public void givenPasswordChanged_whenChangingOwnPassword_thenOtherUsersPasswordRemainsUnchanged() throws Exception {
        String secondUserHashBefore = applicationUserRepository.findByUsernameIgnoreCase(SECOND_USERNAME).orElseThrow().getPassword();
        UserPasswordChangeDto passwordChangeDto = new UserPasswordChangeDto(CURRENT_PASSWORD, NEW_PASSWORD);
        String body = jsonMapper.writeValueAsString(passwordChangeDto);

        this.mockMvc.perform(patch(USERS_BASE_URI + "/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(USERNAME, List.of("ROLE_USER"))))
            .andDo(print())
            .andReturn();

        ApplicationUser secondUser = applicationUserRepository.findByUsernameIgnoreCase(SECOND_USERNAME).orElseThrow();
        ApplicationUser changedUser = applicationUserRepository.findByUsernameIgnoreCase(USERNAME).orElseThrow();

        assertEquals(secondUserHashBefore, secondUser.getPassword());
        assertNotEquals(changedUser.getPassword(), secondUser.getPassword());
    }
}
