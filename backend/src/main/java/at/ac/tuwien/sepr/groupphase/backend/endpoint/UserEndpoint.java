package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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

    /**
     * US4 — Get the public profile of a user by username.
     */
    @Secured("ROLE_USER")
    @GetMapping("/{username}")
    @Operation(summary = "Get public profile of a user by username", security = @SecurityRequirement(name = "apiKey"))
    public UserProfileDetailDto getByUsername(@PathVariable("username") String username) throws NotFoundException {
        LOGGER.info("GET /api/v1/users/{}", username);
        return userService.getUserProfile(username);
    }
}
