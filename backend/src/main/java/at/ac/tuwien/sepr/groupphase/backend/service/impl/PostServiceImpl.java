package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostDetailedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PostService;
import at.ac.tuwien.sepr.groupphase.backend.service.mapper.PostMapper;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validator.PostValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final double MODERATE_PRIVACY_OFFSET = 0.02; // +/- 1.1km
    private final PostRepository postRepository;
    private final ApplicationUserRepository userRepository;
    private final ImgBbRepository imgBbRepository;
    private final PostMapper postMapper;
    private final PostValidator postValidator;

    public PostServiceImpl(PostRepository postRepository,
            ApplicationUserRepository userRepository,
            ImgBbRepository imgBbRepository,
            PostMapper postMapper,
            PostValidator postValidator) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.imgBbRepository = imgBbRepository;
        this.postMapper = postMapper;
        this.postValidator = postValidator;
    }

    @Override
    @Transactional
    public PostSummaryDto createPost(PostCreateDto dto, String username)
            throws ValidationException, UsernameNotFoundException {
        LOGGER.debug("Creating new post for user: {}", username);

        postValidator.validateForCreate(dto);

        ApplicationUser author = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        Post post = postMapper.postCreateDtoToEntity(dto);
        post.setAuthor(author);

        Image imageMetadata = postMapper.postCreateDtoToImageEntity(dto);

        if (imageMetadata.getLocationAccuracy() != null) {
            switch (imageMetadata.getLocationAccuracy()) {
                case HIDDEN:
                    imageMetadata.setLatitude(null);
                    imageMetadata.setLongitude(null);
                    break;
                case MODERATE:
                    if (imageMetadata.getLatitude() != null && imageMetadata.getLongitude() != null) {
                        double latOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                        double lngOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;

                        imageMetadata.setLatitude(imageMetadata.getLatitude() + latOffset);
                        imageMetadata.setLongitude(imageMetadata.getLongitude() + lngOffset);
                    }
                    break;
                case PRECISE:
                default:
                    LOGGER.trace("No coordinate modification needed for accuracy: {}",
                            imageMetadata.getLocationAccuracy());
                    break;
            }
        }

        ImgBbResponse imgBbResponse = imgBbRepository.save(dto.image());

        imageMetadata.setImageUrl(imgBbResponse.data().url());
        imageMetadata.setThumbUrl(imgBbResponse.data().thumb().url());
        imageMetadata.setMediumUrl(imgBbResponse.data().medium().url());

        post.setImage(imageMetadata);

        Post savedPost = postRepository.save(post);

        return new PostSummaryDto(
                savedPost.getId(),
                savedPost.getContent(),
                savedPost.getCreatedAt(),
                savedPost.getImage().getMediumUrl(),
                new ArrayList<>(), // TODO Empty tags for now, implement tag logic later
                imageMetadata.getLatitude(),
                imageMetadata.getLongitude());
    }

    @Override
    @Transactional
    public PostDetailedDto getPost(Long id) throws NotFoundException {
        LOGGER.debug("getPost({})", id);

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Post was not found."));

        return new PostDetailedDto(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                post.getImage().getLongitude(),
                post.getImage().getLatitude(),
                post.getImage().getIso(),
                post.getImage().getShutterSpeed(),
                post.getImage().getAperture(),
                post.getImage().getFocalLength(),
                post.getImage().getCamera(),
                post.getImage().getLocationAccuracy(),
                post.getImage().getCreatedAt(),
                post.getImage().getImageUrl(),
                post.getAuthor().getUsername(),
                post.getAuthor().getDisplayName(),
                post.getAuthor().getAvatarUrl()
                );
    }
}