package at.ac.tuwien.sepr.groupphase.backend.service.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapQueryDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class MapValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public void validateMapQuery(MapQueryDto query) throws ValidationException {
        LOGGER.trace("validateMapQuery({})", query);
        List<String> validationErrors = new ArrayList<>();

        if (query.query() != null && query.query().length() > 255) {
            validationErrors.add("Query must not exceed 255 characters.");
        }

        if (query.from() == null) {
            validationErrors.add("From date must be provided.");
        }
        if (query.to() == null) {
            validationErrors.add("To date must be provided.");
        }

        if (query.from() != null && query.to() != null) {
            if (query.from().isAfter(query.to())) {
                validationErrors.add("From date must be before or equal to the to date.");
            }
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of map query failed", validationErrors);
        }
    }
}
