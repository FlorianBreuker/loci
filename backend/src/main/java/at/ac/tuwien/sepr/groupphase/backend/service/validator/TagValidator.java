package at.ac.tuwien.sepr.groupphase.backend.service.validator;

import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class TagValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validates a tag before creating.
     *
     * @param tag the tag {@link String} to validate
     * @throws ValidationException if validation fails
     */
    public void validateForCreate(String tag) throws ValidationException {
        LOGGER.trace("validateForCreate({})", tag);
        List<String> validationErrors = new ArrayList<>();

        if (tag.length() > 255) {
            validationErrors.add("Tag must not be longer than 255 characters");
        }

        if (tag.isEmpty()) {
            validationErrors.add("Tag must not be empty");
        }

        if (tag.contains(" ")) {
            validationErrors.add("Tag must not contain spaces");
        }

        if (!tag.matches("[\\p{L}\\p{N} ]+")) {
            validationErrors.add("Tag must not contain special characters");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of tag create failed", validationErrors);
        }
    }
}