package at.ac.tuwien.sepr.groupphase.backend.service.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.post.PostEditDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.lang.invoke.MethodHandles;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class PostValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    // 32 MB in bytes: 32 * 1024 * 1024
    private static final double MAX_FILE_SIZE_MB = 32;

    /**
     * Validates a post before creation, specifically checking constraints like image size.
     *
     * @param post the {@link PostCreateDto} to validate
     * @throws ValidationException if validation fails
     */
    public void validateForCreate(PostCreateDto post) throws ValidationException {
        LOGGER.trace("validateForCreate({})", post);
        List<String> validationErrors = new ArrayList<>();

        MultipartFile image = post.image();

        if (image == null || image.isEmpty()) {
            validationErrors.add("An image must be provided");
        } else if ((image.getSize() / (1024.0 * 1024.0)) > MAX_FILE_SIZE_MB) {
            validationErrors.add("Image size exceeds limit of 32 MB.");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of post for create failed", validationErrors);
        }
    }

    /**
     * Validates a post before editing.
     *
     * @param post the {@link PostEditDto} to validate
     * @throws ValidationException if validation fails
     */
    public void validateForEdit(PostEditDto post) throws ValidationException {
        LOGGER.trace("validateForEdit({})", post);
        List<String> validationErrors = new ArrayList<>();

        if (post.latitude() != null && (post.latitude() > 180 || post.latitude() < -180)) {
            validationErrors.add("Latitude must be between -180 and 180");
        }

        if (post.longitude() != null && (post.longitude() > 180 || post.longitude() < -180)) {
            validationErrors.add("Longitude must be between -180 and 180");
        }

        if (post.imageCreatedAt() != null && post.imageCreatedAt().isAfter(OffsetDateTime.now())) {
            validationErrors.add("Image could not be taken in the future");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of post for create failed", validationErrors);
        }
    }

    /**
     * Validates pagination parameters for followed-feed retrieval.
     *
     * @param page page index, zero-based
     * @param size page size
     * @throws ValidationException if pagination parameters are out of allowed range
     */
    public void validateFeedPagination(int page, int size) throws ValidationException {
        LOGGER.trace("validateFeedPagination(page={}, size={})", page, size);
        List<String> validationErrors = new ArrayList<>();

        if (page < 0) {
            validationErrors.add("page must be >= 0");
        }

        if (size < 1 || size > 100) {
            validationErrors.add("size must be between 1 and 100");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of feed pagination failed", validationErrors);
        }
    }
}