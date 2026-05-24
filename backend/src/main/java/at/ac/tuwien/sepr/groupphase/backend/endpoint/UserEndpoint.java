package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NetworkUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserPasswordChangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
    public void changePassword(
        @AuthenticationPrincipal String username,
        @Valid @RequestBody UserPasswordChangeDto userPasswordChangeDto)
        throws ValidationException, ConflictException {
        LOGGER.info("PATCH /api/v1/users/password");
        userService.changePassword(username, userPasswordChangeDto);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/profile")
    public UserProfileDto updateProfile(@AuthenticationPrincipal String username, @Valid @ModelAttribute UserProfileUpdateDto userProfileUpdateDto) throws ValidationException {
        LOGGER.info("PATCH /api/v1/users/profile");
        return userService.updateProfile(username, userProfileUpdateDto);
    }

    /**
     * US4 and US37 — Get the public profile of a user by username.
     */
    @Secured("ROLE_USER")
    @GetMapping("/{username}")
    @Operation(summary = "Get public profile of a user by username", security = @SecurityRequirement(name = "apiKey"))
    public UserProfileDetailDto getByUsername(
        @AuthenticationPrincipal String currentUsername,
        @PathVariable("username") String targetUsername) throws NotFoundException {
        LOGGER.info("GET /api/v1/users/{} requested by {}", targetUsername, currentUsername);
        return userService.getUserProfile(currentUsername, targetUsername);
    }

    /**
     * Gets the preferences and locations of the authenticated user.
     *
     * @param username the authenticated username
     * @return preferences and locations of the user
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/profile/preferences")
    public PreferencesLocationDto getPreferencesLocations(@AuthenticationPrincipal String username) {
        LOGGER.info("GET /api/v1/users/profile/preferences");
        return userService.getPreferencesLocations(username);
    }

    /**
     * Deletes a user by their username.
     *
     * @param username to delete the user
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/profile")
    public void deleteProfile(@AuthenticationPrincipal String username) {
        LOGGER.info("DELETE /api/v1/users/profile");
        userService.deleteProfile(username);
    }

    /**
     * US37 — Follow a user.
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/{username}/follow")
    @Operation(summary = "Follow a user", security = @SecurityRequirement(name = "apiKey"))
    public void followUser(
        @AuthenticationPrincipal String currentUsername,
        @PathVariable("username") String targetUsername) throws ConflictException, NotFoundException {
        LOGGER.info("POST /api/v1/users/{}/follow requested by {}", targetUsername, currentUsername);
        userService.followUser(currentUsername, targetUsername);
    }

    /**
     * US37 — Unfollow a user.
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{username}/follow")
    @Operation(summary = "Unfollow a user", security = @SecurityRequirement(name = "apiKey"))
    public void unfollowUser(
        @AuthenticationPrincipal String currentUsername,
        @PathVariable("username") String targetUsername) throws ConflictException, NotFoundException {
        LOGGER.info("DELETE /api/v1/users/{}/follow requested by {}", targetUsername, currentUsername);
        userService.unfollowUser(currentUsername, targetUsername);
    }

    /**
     * US38 — Get the follower list of a user.
     */
    @Secured("ROLE_USER")
    @GetMapping("/{username}/followers")
    @Operation(summary = "Get the follower list of a user", security = @SecurityRequirement(name = "apiKey"))
    public List<NetworkUserDto> getFollowers(@PathVariable("username") String username) throws NotFoundException {
        LOGGER.info("GET /api/v1/users/{}/followers", username);
        return userService.getFollowers(username);
    }

    /**
     * US38 — Get the following list of a user.
     */
    @Secured("ROLE_USER")
    @GetMapping("/{username}/following")
    @Operation(summary = "Get the following list of a user", security = @SecurityRequirement(name = "apiKey"))
    public List<NetworkUserDto> getFollowing(@PathVariable("username") String username) throws NotFoundException {
        LOGGER.info("GET /api/v1/users/{}/following", username);
        return userService.getFollowing(username);
    }

    /**
     * US40 — Get all geotagged post pins for a user's profile map.
     */
    @Secured("ROLE_USER")
    @GetMapping("/{username}/map-pins")
    @Operation(summary = "Get all geotagged post pins for a user's profile map",
        security = @SecurityRequirement(name = "apiKey"))
    public List<MapPostPinDto> getProfileMapPins(@PathVariable("username") String username) {
        LOGGER.info("GET /api/v1/users/{}/map-pins", username);
        return userService.getProfileMapPins(username);
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/{username}/ban")
    public void banUser(@PathVariable("username") String username) throws ConflictException {
        LOGGER.info("Ban /api/v1/users/{}/ban", username);
        userService.setBanOfUser(username, true);
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/{username}/unban")
    public void unbanUser(@PathVariable("username") String username) throws ConflictException {
        LOGGER.info("Unban /api/v1/users/{}/unban", username);
        userService.setBanOfUser(username, false);
    }

}
