package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapQueryDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.MapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/maps")
public class MapEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final MapService mapService;

    public MapEndpoint(MapService mapService) {
        this.mapService = mapService;
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/friends")
    public List<MapPostPinDto> getFriendsPosts(@AuthenticationPrincipal String username, MapQueryDto requestDto) throws ValidationException {
        LOGGER.info("GET /api/v1/maps/friends for user: {} with query: {}", username, requestDto.query());
        return mapService.getFriendsPosts(username, requestDto);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/foryou")
    public List<MapPostPinDto> getForYouPosts(@AuthenticationPrincipal String username, MapQueryDto requestDto) throws ValidationException {
        LOGGER.info("GET /api/v1/maps/foryou for user: {} with query: {}", username, requestDto.query());
        return mapService.getForYouPosts(username, requestDto);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/discover")
    public List<MapPostPinDto> getDiscoverPosts(@AuthenticationPrincipal String username, MapQueryDto requestDto) throws ValidationException {
        LOGGER.info("GET /api/v1/maps/discover for user: {} with query: {}", username, requestDto.query());
        return mapService.getDiscoverPosts(username, requestDto);
    }
}