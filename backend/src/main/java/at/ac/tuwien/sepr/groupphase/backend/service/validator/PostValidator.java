package at.ac.tuwien.sepr.groupphase.backend.service.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.lang.invoke.MethodHandles;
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
}