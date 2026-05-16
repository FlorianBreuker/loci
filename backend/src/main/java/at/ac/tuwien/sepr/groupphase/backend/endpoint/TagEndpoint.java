package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import jakarta.annotation.security.PermitAll;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping(value = "/api/v1/tags")
public class TagEndpoint {

    private final TagService tagService;

    public TagEndpoint(TagService tagService) {
        this.tagService = tagService;
    }

    @PermitAll
    @GetMapping("/options")
    public PreferencesLocationDto getProfileOptions() {
        return tagService.getOptions();
    }
}