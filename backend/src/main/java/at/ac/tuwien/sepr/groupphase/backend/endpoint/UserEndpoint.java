package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostMapPinDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserPasswordChangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/users")
public class UserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final UserService userService;

    @Autowired
    public UserEndpoint(UserService userService) {
        this.userService = userService;
    }

    @Secured("ROLE_ADMIN")
    @GetMapping
    @Operation(summary = "Get list of users without details", security = @SecurityRequirement(name = "apiKey"))
    public List<UserProfileDto> findAll() {
        LOGGER.info("GET /api/v1/users");
        return userService.findAll();
    }

    @PermitAll
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public UserProfileDto create(@Valid @ModelAttribute UserCreateDto userCreateDto)
        throws ValidationException, ConflictException {
        LOGGER.info("POST /api/v1/users body: {}", userCreateDto);
        return userService.create(userCreateDto);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/password")
    public void changePassword(@AuthenticationPrincipal String username, @Valid @RequestBody UserPasswordChangeDto userPasswordChangeDto) throws ValidationException, ConflictException {
        LOGGER.info("PATCH /api/v1/users/password");
        userService.changePassword(username, userPasswordChangeDto);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/profile")
    public UserProfileDto updateProfile(@AuthenticationPrincipal String username, @Valid @ModelAttribute UserProfileUpdateDto userProfileUpdateDto) {
        LOGGER.info("PATCH /api/v1/users/profile");
        return userService.updateProfile(username, userProfileUpdateDto);
    }

    /**
     * US4 & US37 — Get the public profile of a user by username.
     */
    @Secured("ROLE_USER")
    @GetMapping("/{username}")
    @Operation(summary = "Get public profile of a user by username", security = @SecurityRequirement(name = "apiKey"))
    public UserProfileDetailDto getByUsername(@AuthenticationPrincipal String currentUsername, @PathVariable("username") String targetUsername) throws NotFoundException {
        LOGGER.info("GET /api/v1/users/{} requested by {}", targetUsername, currentUsername);
        return userService.getUserProfile(currentUsername, targetUsername);
    }




    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/profile")
    public void deleteProfile(@AuthenticationPrincipal String username) {
        LOGGER.info("DELETE /api/v1/users/profile");
        userService.deleteProfile(username);
    }

    /**
     * US37 — Follow a user
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/{username}/follow")
    @Operation(summary = "Follow a user", security = @SecurityRequirement(name = "apiKey"))
    public void followUser(@AuthenticationPrincipal String currentUsername, @PathVariable("username") String targetUsername) throws ConflictException, NotFoundException {
        LOGGER.info("POST /api/v1/users/{}/follow requested by {}", targetUsername, currentUsername);
        userService.followUser(currentUsername, targetUsername);
    }

    /**
     * US37 — Unfollow a user
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{username}/follow")
    @Operation(summary = "Unfollow a user", security = @SecurityRequirement(name = "apiKey"))
    public void unfollowUser(@AuthenticationPrincipal String currentUsername, @PathVariable("username") String targetUsername) throws ConflictException, NotFoundException {
        LOGGER.info("DELETE /api/v1/users/{}/follow requested by {}", targetUsername, currentUsername);
        userService.unfollowUser(currentUsername, targetUsername);
    }
}