package at.ac.tuwien.sepr.groupphase.backend.service.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserRepository applicationUserRepository;

    public UserValidator(ApplicationUserRepository applicationUserRepository) {
        this.applicationUserRepository = applicationUserRepository;
    }

    /**
     * Validates an owner before creation, ensuring all fields meet constraints and checking for conflicts.
     *
     * @param user the {@link UserCreateDto} to validate
     * @throws ValidationException if validation fails
     * @throws ConflictException   if conflicts with existing data are detected
     */
    public void validateForCreate(
        UserCreateDto user
    ) throws ValidationException, ConflictException {
        LOGGER.trace("validateForCreate({})", user);
        List<String> validationErrors = new ArrayList<>();
        List<String> conflictErrors = new ArrayList<>();

        if (!user.email().contains("@")) {
            validationErrors.add("Email address is not valid");
        }

        if (applicationUserRepository.existsApplicationUsersByEmail(user.email())) {
            conflictErrors.add("Email is already taken");
        }

        if (applicationUserRepository.existsApplicationUsersByUsername(user.username())) {
            conflictErrors.add("Username is already taken");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user for create failed", validationErrors);
        }

        if (!conflictErrors.isEmpty()) {
            throw new ConflictException("Validation of user for create failed", conflictErrors);
        }
    }
}