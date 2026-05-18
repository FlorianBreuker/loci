package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FeedPostDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationResult;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostDetailedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.post.PostEditDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.PostTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.TagGenerationTask;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagGenerationTaskRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.PostService;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import at.ac.tuwien.sepr.groupphase.backend.service.mapper.PostMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.validator.PostValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final double MODERATE_PRIVACY_OFFSET = 0.08; //+/- 4.4km
    private final PostRepository postRepository;
    private final ApplicationUserRepository userRepository;
    private final ImgBbRepository imgBbRepository;
    private final PostMapper postMapper;
    private final PostValidator postValidator;
    private final TagGenerationTaskRepository taskRepository;
    private final LocationService locationService;
    private final TagService tagService;

    public PostServiceImpl(PostRepository postRepository,
                           ApplicationUserRepository userRepository,
                           ImgBbRepository imgBbRepository,
                           PostMapper postMapper,
                           PostValidator postValidator,
                           TagGenerationTaskRepository taskRepository, LocationService locationService, TagService tagService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.imgBbRepository = imgBbRepository;
        this.postMapper = postMapper;
        this.postValidator = postValidator;
        this.taskRepository = taskRepository;
        this.locationService = locationService;
        this.tagService = tagService;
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

        Double exactLat = imageMetadata.getLatitude();
        Double exactLon = imageMetadata.getLongitude();
        LocationResult locationResult = null;

        LocationAccuracy accuracy = imageMetadata.getLocationAccuracy();

        if (accuracy == LocationAccuracy.HIDDEN) {
            LOGGER.trace("Location is HIDDEN. Skipping Nominatim API call.");
            imageMetadata.setLatitude(null);
            imageMetadata.setLongitude(null);
        } else {
            if (exactLat != null && exactLon != null) {
                locationResult = locationService.getLocationDetails(exactLat, exactLon);
            }

            if (accuracy == LocationAccuracy.MODERATE) {
                if (locationResult != null && locationResult.minLat() != null) {
                    double randomLat = ThreadLocalRandom.current().nextDouble(locationResult.minLat(), locationResult.maxLat());
                    double randomLon = ThreadLocalRandom.current().nextDouble(locationResult.minLon(), locationResult.maxLon());
                    imageMetadata.setLatitude(randomLat);
                    imageMetadata.setLongitude(randomLon);
                } else if (exactLat != null && exactLon != null) {
                    double latOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                    double lngOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                    imageMetadata.setLatitude(exactLat + latOffset);
                    imageMetadata.setLongitude(exactLon + lngOffset);
                }
            }
        }

        ImgBbResponse imgBbResponse = imgBbRepository.save(dto.image());

        imageMetadata.setImageUrl(imgBbResponse.data().url());
        imageMetadata.setThumbUrl(imgBbResponse.data().thumb().url());
        imageMetadata.setMediumUrl(imgBbResponse.data().medium() != null ? imgBbResponse.data().medium().url() : imgBbResponse.data().url());
        post.setImage(imageMetadata);

        List<String> startingTags = new ArrayList<>();
        if (locationResult != null && locationResult.name() != null) {
            Tag locTag = tagService.getOrCreateTag(locationResult.name(), TagType.LOCATION);
            PostTag locPostTag = new PostTag();
            locPostTag.setTag(locTag);
            locPostTag.setGenerated(true);
            post.addPostTag(locPostTag);

            startingTags.add(locationResult.name());
        }

        Post savedPost = postRepository.save(post);

        TagGenerationTask task = new TagGenerationTask();
        task.setPostId(savedPost.getId());
        task.setNextAttemptAt(LocalDateTime.now());
        taskRepository.save(task);

        return new PostSummaryDto(
            savedPost.getId(),
            savedPost.getContent(),
            savedPost.getCreatedAt(),
            savedPost.getImage().getMediumUrl(),
            startingTags,
            imageMetadata.getLatitude(),
            imageMetadata.getLongitude());
    }

    @Override
    @Transactional
    public PostSummaryDto editPost(Long id, PostEditDto edit, String currentUsername) throws ValidationException {
        LOGGER.debug("Editing post: {}", id);

        postValidator.validateForEdit(edit);

        Post post = postRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No post found with ID: " + id));

        if (!post.getAuthor().getUsername().equalsIgnoreCase(currentUsername)) {
            throw new AccessDeniedException("You do not have permission to edit this post.");
        }

        if (edit.content() != null) {
            post.setContent(edit.content());
        }

        Image imageMetadata = post.getImage();
        if (imageMetadata == null) {
            throw new NotFoundException("No image found for post with ID: " + id);
        }

        if (edit.iso() != null) {
            imageMetadata.setIso(edit.iso());
        }
        if (edit.shutterSpeed() != null) {
            imageMetadata.setShutterSpeed(edit.shutterSpeed());
        }
        if (edit.aperture() != null) {
            imageMetadata.setAperture(edit.aperture());
        }
        if (edit.focalLength() != null) {
            imageMetadata.setFocalLength(edit.focalLength());
        }
        if (edit.camera() != null) {
            imageMetadata.setCamera(edit.camera());
        }
        if (edit.imageCreatedAt() != null) {
            imageMetadata.setCreatedAt(edit.imageCreatedAt());
        }

        if (edit.locationAccuracy() != null) {
            imageMetadata.setLocationAccuracy(edit.locationAccuracy());
        }

        LocationAccuracy currentAccuracy = imageMetadata.getLocationAccuracy();
        Double latToProcess = edit.latitude() != null ? edit.latitude() : imageMetadata.getLatitude();
        Double lonToProcess = edit.longitude() != null ? edit.longitude() : imageMetadata.getLongitude();

        LocationResult locationResult = null;

        if (currentAccuracy == LocationAccuracy.HIDDEN) {
            imageMetadata.setLatitude(null);
            imageMetadata.setLongitude(null);
        } else if (latToProcess != null && lonToProcess != null) {
            boolean coordsChanged = edit.latitude() != null || edit.longitude() != null;

            if (coordsChanged || currentAccuracy == LocationAccuracy.MODERATE) {
                locationResult = locationService.getLocationDetails(latToProcess, lonToProcess);
            }

            if (currentAccuracy == LocationAccuracy.MODERATE) {
                if (locationResult != null && locationResult.minLat() != null) {
                    double randomLat = ThreadLocalRandom.current().nextDouble(locationResult.minLat(), locationResult.maxLat());
                    double randomLon = ThreadLocalRandom.current().nextDouble(locationResult.minLon(), locationResult.maxLon());
                    imageMetadata.setLatitude(randomLat);
                    imageMetadata.setLongitude(randomLon);
                } else {
                    double latOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                    double lngOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                    imageMetadata.setLatitude(latToProcess + latOffset);
                    imageMetadata.setLongitude(lonToProcess + lngOffset);
                }
            } else {
                imageMetadata.setLatitude(latToProcess);
                imageMetadata.setLongitude(lonToProcess);
            }
        }

        if (locationResult != null && locationResult.name() != null) {
            if (post.getPostTags() != null) {
                post.getPostTags().removeIf(postTag ->
                    postTag.getGenerated() && postTag.getTag().getType() == TagType.LOCATION
                );
            }

            Tag locTag = tagService.getOrCreateTag(locationResult.name(), TagType.LOCATION);
            PostTag locPostTag = new PostTag();
            locPostTag.setTag(locTag);
            locPostTag.setGenerated(true);

            post.addPostTag(locPostTag);
        }

        Post savedPost = postRepository.save(post);

        List<String> existingTags = new ArrayList<>();
        if (savedPost.getPostTags() != null) {
            existingTags = savedPost.getPostTags().stream()
                .map(postTag -> postTag.getTag().getName())
                .collect(Collectors.toList());
        }

        return new PostSummaryDto(
            savedPost.getId(),
            savedPost.getContent(),
            savedPost.getCreatedAt(),
            imageMetadata.getMediumUrl(),
            existingTags,
            imageMetadata.getLatitude(),
            imageMetadata.getLongitude()
        );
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

    @Override
    @Transactional(readOnly = true)
    public List<FeedPostDto> getFollowedFeed(String username) {
        LOGGER.debug("getFollowedFeed({})", username);
        return postRepository.findFollowedFeedByRecency(username);
    }
}