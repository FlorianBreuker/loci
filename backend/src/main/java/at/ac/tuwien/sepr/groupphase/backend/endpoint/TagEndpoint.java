package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;


@RestController
@RequestMapping(value = "/api/v1/tags")
public class TagEndpoint {

    private final TagService tagService;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public TagEndpoint(TagService tagService) {
        this.tagService = tagService;
    }

    @PermitAll
    @GetMapping("/options")
    public PreferencesLocationDto getProfileOptions(
        @RequestParam(name = "days", defaultValue = "30") int days,
        @RequestParam(name = "limit", defaultValue = "20") int limit) {
        LOGGER.trace("GET Tags");
        return tagService.getOptions(days, limit);
    }
}