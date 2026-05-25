package at.ac.tuwien.sepr.groupphase.backend.service.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;
    private final TagRepository tagRepository;

    public UserValidator(ApplicationUserRepository applicationUserRepository, PasswordEncoder passwordEncoder, TagRepository tagRepository) {
        this.applicationUserRepository = applicationUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tagRepository = tagRepository;
    }

    /**
     * Validates user data before creation, ensuring all fields meet constraints and checking for conflicts.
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

        if (user.username().contains(" ")) {
            validationErrors.add("Username must not contain any whitespace");
        }

        if (applicationUserRepository.existsApplicationUsersByEmail(user.email())) {
            conflictErrors.add("Email is already taken");
        }

        if (applicationUserRepository.existsApplicationUsersByUsername(user.username())) {
            conflictErrors.add("Username is already taken");
        }

        validateTags(user.preferences(), TagType.CONTENT, "Preferences", validationErrors);
        validateTags(user.locations(), TagType.LOCATION, "Locations", validationErrors);

        if (!user.password().equals(user.confirmPassword())) {
            validationErrors.add("Password and confirm password do not match");
        }

        if (!conflictErrors.isEmpty()) {
            throw new ConflictException("Validation of user for create failed", conflictErrors);
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user for create failed", validationErrors);
        }
    }

    /**
     * Validates user data before update, ensuring all fields meet constraints and checking for conflicts.
     *
     * @param user the {@link UserProfileUpdateDto} to validate
     * @throws ValidationException if validation fails
     */
    public void validateForUpdate(UserProfileUpdateDto user) throws ValidationException {
        LOGGER.trace("validateForUpdate({})", user);

        List<String> validationErrors = new ArrayList<>();

        if (user.preferences() != null) {
            validateTags(user.preferences(), TagType.CONTENT, "Preferences", validationErrors);
        }
        if (user.locations() != null) {
            validateTags(user.locations(), TagType.LOCATION, "Locations", validationErrors);
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user update failed", validationErrors);
        }
    }
    /**
     * Validate the password change request for a user.
     * Created with AI-support
     *
     * @param user            the current user entity
     * @param currentPassword current password
     * @param newPassword     new password
     * @throws ValidationException if validation fails
     * @throws ConflictException   if update conflicts with current user state
     */

    public void validateForPasswordChange(ApplicationUser user, String currentPassword, String newPassword) throws ValidationException, ConflictException {
        LOGGER.trace("validateForPasswordChange({})", user.getUsername());
        List<String> validationErrors = new ArrayList<>();
        List<String> conflictErrors = new ArrayList<>();

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            validationErrors.add("Current password is incorrect");
        }

        if (currentPassword.equals(newPassword)) {
            conflictErrors.add("New password must be different from current password");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user password change failed", validationErrors);
        }

        if (!conflictErrors.isEmpty()) {
            throw new ConflictException("Validation of user password change failed", conflictErrors);
        }
    }

    private void validateTags(String[] tags, TagType expectedType, String fieldName, List<String> errors) {
        if (tags == null) {
            return;
        }

        List<String> unknownTags = new ArrayList<>();
        boolean containsEmptyValue = false;

        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                containsEmptyValue = true;
                continue;
            }

            String normalized = tag.trim();

            if (!tagRepository.existsByNameAndType(normalized, expectedType)) {
                unknownTags.add(normalized);
            }
        }

        if (!unknownTags.isEmpty()) {
            errors.add(fieldName + " contains unknown tags: " + String.join(", ", unknownTags));
        }

        if (containsEmptyValue) {
            errors.add(fieldName + " must not contain empty values");
        }
    }

}
