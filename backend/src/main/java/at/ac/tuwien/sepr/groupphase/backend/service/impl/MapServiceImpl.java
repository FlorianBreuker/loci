package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapQueryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MapService;
import at.ac.tuwien.sepr.groupphase.backend.service.validator.MapValidator;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MapServiceImpl implements MapService {

    private final PostRepository postRepository;
    private final MapValidator mapValidator;

    public MapServiceImpl(PostRepository postRepository, MapValidator mapValidator) {
        this.postRepository = postRepository;
        this.mapValidator = mapValidator;
    }

    @Override
    @Transactional
    public List<MapPostPinDto> getFriendsPosts(String username, MapQueryDto query) throws ValidationException {
        mapValidator.validateMapQuery(query);
        return postRepository.findFriendsPostsAsPins(
            username,
            query.from(),
            query.to(),
            LocationAccuracy.HIDDEN
        );
    }

    @Override
    public List<MapPostPinDto> getForYouPosts(String username, MapQueryDto query) throws ValidationException {
        mapValidator.validateMapQuery(query);
        Pageable limit = PageRequest.of(0, 500);
        return postRepository.findForYouPostsAsPins(
            username,
            query.from(),
            query.to(),
            LocationAccuracy.HIDDEN,
            limit
        );
    }

    @Override
    public List<MapPostPinDto> getDiscoverPosts(String username, MapQueryDto query) throws ValidationException {
        mapValidator.validateMapQuery(query);
        Pageable limit = PageRequest.of(0, 500);
        return postRepository.findAllPostsAsPins(query.from(), query.to(), limit);
    }
}
