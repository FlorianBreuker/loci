package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FeedPostDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LikeStatusDto;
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
import at.ac.tuwien.sepr.groupphase.backend.entity.UserTag;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final double MODERATE_PRIVACY_OFFSET = 0.08; //+/- 4.4km
    private static final char LOCATION_TAG_DELIMITER = '~';
    private static final char CONTENT_TAG_DELIMITER = '#';
    private static final int MAX_HIDDEN_TAGS = 20;
    private static final int MAX_COUNTER = 5;
    private static final int TAGS_TO_PROCESS = 5;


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
    public PostSummaryDto createPost(PostCreateDto dto, String username) throws ValidationException, UsernameNotFoundException {
        LOGGER.debug("Creating new post for user: {}", username);

        postValidator.validateForCreate(dto);

        ApplicationUser author = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        Post post = postMapper.postCreateDtoToEntity(dto);

        if (dto.content() != null) {
            applyManualTags(post, dto.content());
        }

        post.setAuthor(author);

        if (dto.content() != null && !dto.content().isBlank()) {
            applyManualTags(post, dto.content());
        }

        Image imageMetadata = postMapper.postCreateDtoToImageEntity(dto);

        ImgBbResponse imgBbResponse = imgBbRepository.save(dto.image());
        imageMetadata.setImageUrl(imgBbResponse.data().url());
        imageMetadata.setThumbUrl(imgBbResponse.data().thumb().url());
        imageMetadata.setMediumUrl(imgBbResponse.data().medium() != null ? imgBbResponse.data().medium().url() : imgBbResponse.data().url());
        post.setImage(imageMetadata);

        LocationResult locationResult = applyLocationPrivacy(
            imageMetadata.getLatitude(),
            imageMetadata.getLongitude(),
            imageMetadata.getLocationAccuracy(),
            imageMetadata,
            true
        );

        applyLocationTag(post, locationResult);

        Post savedPost = postRepository.save(post);

        TagGenerationTask task = new TagGenerationTask();
        task.setPostId(savedPost.getId());
        task.setNextAttemptAt(LocalDateTime.now());
        taskRepository.save(task);

        return postMapper.postEntityToPostSummaryDto(savedPost);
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
            applyManualTags(post, edit.content());
        }

        Image imageMetadata = post.getImage();
        if (imageMetadata == null) {
            throw new NotFoundException("No image found for post with ID: " + id);
        }

        updateImageMetadata(imageMetadata, edit);

        Double exactLat = edit.latitude() != null ? edit.latitude() : imageMetadata.getLatitude();
        Double exactLon = edit.longitude() != null ? edit.longitude() : imageMetadata.getLongitude();

        boolean coordsChanged =
            (edit.latitude() != null && !Objects.equals(edit.latitude(), imageMetadata.getLatitude())) || (edit.longitude() != null && !Objects.equals(edit.longitude(), imageMetadata.getLongitude()));

        LocationResult locationResult = applyLocationPrivacy(
            exactLat,
            exactLon,
            imageMetadata.getLocationAccuracy(),
            imageMetadata,
            coordsChanged
        );

        if (locationResult != null) {
            applyLocationTag(post, locationResult);
        }

        Post savedPost = postRepository.save(post);

        return postMapper.postEntityToPostSummaryDto(savedPost);
    }

    @Override
    @Transactional
    public void deletePost(Long id, String username) throws NotFoundException, AccessDeniedException {
        LOGGER.debug("deletePost({}) by user: {}", id, username);

        Post post = postRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No post found with ID: " + id));

        if (!post.getAuthor().getUsername().equalsIgnoreCase(username)) {
            throw new AccessDeniedException("You do not have permission to delete this post.");
        }

        for (ApplicationUser likedBy : new ArrayList<>(post.getLikedBy())) {
            likedBy.getLikedPosts().remove(post);
        }

        postRepository.delete(post);
    }

    @Override
    @Transactional
    public void deletePostAsAdmin(Long id) throws NotFoundException {
        LOGGER.debug("deletePost({}) by admin", id);

        Post post = postRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No post found with ID: " + id));

        for (ApplicationUser likedBy : new ArrayList<>(post.getLikedBy())) {
            likedBy.getLikedPosts().remove(post);
        }

        postRepository.delete(post);
    }

    @Override
    @Transactional
    public PostDetailedDto getPost(Long id) throws NotFoundException {
        LOGGER.debug("getPost({})", id);

        Post post = postRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(
                "Post was not found."));

        return postMapper.postEntityToPostDetailedDto(post);
    }

    @Override
    @Transactional
    public List<PostDetailedDto> getAll() {
        LOGGER.debug("getAll()");
        List<Post> postsRaw = postRepository.findAll();
        List<PostDetailedDto> allPostDetailedDto = new ArrayList<>();
        for (Post post : postsRaw) {
            allPostDetailedDto.add(postMapper.postEntityToPostDetailedDto(post));
        }
        return allPostDetailedDto;
    }

    @Override
    @Transactional(readOnly = true)
    public Slice<FeedPostDto> getFollowedFeed(String username, int page, int size) throws ValidationException {
        LOGGER.debug("getFollowedFeed({}, page={}, size={})", username, page, size);
        postValidator.validateFeedPagination(page, size);
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findFollowedFeedByRecency(username, pageable);
    }

    private LocationResult applyLocationPrivacy(Double exactLat, Double exactLon, LocationAccuracy accuracy, Image imageMetadata, boolean fetchLocationDetails) {
        if (accuracy == LocationAccuracy.HIDDEN) {
            LOGGER.trace("Location is HIDDEN. Skipping Nominatim API call.");
            imageMetadata.setLatitude(null);
            imageMetadata.setLongitude(null);
            return null;
        }

        if (exactLat == null || exactLon == null) {
            return null;
        }

        LocationResult locationResult = null;

        if (fetchLocationDetails || accuracy == LocationAccuracy.MODERATE) {
            locationResult = locationService.getLocationDetails(exactLat, exactLon);
        }

        if (accuracy == LocationAccuracy.MODERATE) {
            if (locationResult != null && locationResult.minLat() != null) {
                double randomLat = ThreadLocalRandom.current().nextDouble(locationResult.minLat(), locationResult.maxLat());
                double randomLon = ThreadLocalRandom.current().nextDouble(locationResult.minLon(), locationResult.maxLon());
                imageMetadata.setLatitude(randomLat);
                imageMetadata.setLongitude(randomLon);
            } else {
                double latOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                double lngOffset = (ThreadLocalRandom.current().nextDouble() - 0.5) * MODERATE_PRIVACY_OFFSET;
                imageMetadata.setLatitude(exactLat + latOffset);
                imageMetadata.setLongitude(exactLon + lngOffset);
            }
        } else {
            imageMetadata.setLatitude(exactLat);
            imageMetadata.setLongitude(exactLon);
        }

        return locationResult;
    }

    private void applyLocationTag(Post post, LocationResult locationResult) throws ValidationException {
        if (locationResult == null || locationResult.locationNames() == null) {
            return;
        }

        if (post.getPostTags() != null) {
            post.getPostTags().removeIf(postTag ->
                postTag.getGenerated() && postTag.getTag().getType() == TagType.LOCATION
            );
        }

        if (!locationResult.locationNames().isEmpty()) {
            for (String locName : locationResult.locationNames()) {
                Tag locTag = tagService.getOrCreateTag(locName.replace(" ", "-"), TagType.LOCATION);
                PostTag locPostTag = new PostTag();
                locPostTag.setTag(locTag);
                locPostTag.setGenerated(true);
                post.addPostTag(locPostTag);
            }
        }
    }

    private void applyManualTags(Post post, String content) throws ValidationException {
        if (post.getPostTags() != null) {
            post.getPostTags().removeIf(postTag -> !postTag.getGenerated());
        }

        List<Tag> manualTags = retrieveTagsFromCaption(content);
        for (Tag tag : manualTags) {
            PostTag manualPostTag = new PostTag();
            manualPostTag.setTag(tag);
            manualPostTag.setGenerated(false);
            post.addPostTag(manualPostTag);
        }
    }

    private void updateImageMetadata(Image imageMetadata, PostEditDto edit) {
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
    }

    private List<Tag> retrieveTagsFromCaption(String caption) throws ValidationException {
        List<Tag> tags = new ArrayList<>();

        Pattern pattern = Pattern.compile("(?:^|\\s)([#~][^\\s]*[a-zA-Z0-9À-ÿ_])");
        Matcher matcher = pattern.matcher(caption);

        while (matcher.find()) {
            String token = matcher.group(1);
            if (token.charAt(0) == CONTENT_TAG_DELIMITER) {
                tags.add(tagService.getOrCreateTag(token.substring(1), TagType.CONTENT));
            } else if (token.charAt(0) == LOCATION_TAG_DELIMITER) {
                tags.add(tagService.getOrCreateTag(token.substring(1), TagType.LOCATION));
            }
        }

        return tags;
    }

    @Override
    @Transactional(readOnly = true)
    public LikeStatusDto getLikeStatus(Long postId, String username) throws NotFoundException {
        LOGGER.debug("getLikeStatus for post {} by user {}", postId, username);

        ApplicationUser user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("User not found"));
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new NotFoundException("Post not found"));

        boolean liked = user.getLikedPosts().contains(post);
        return new LikeStatusDto(post.getLikedBy().size(), liked);
    }

    @Override
    @Transactional
    public LikeStatusDto toggleLike(Long postId, String username) throws NotFoundException {
        LOGGER.debug("Toggling like for post {} by user {}", postId, username);

        ApplicationUser user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("User not found"));
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new NotFoundException("Post not found"));

        boolean isAlreadyLiked = user.getLikedPosts().contains(post);

        if (isAlreadyLiked) {
            user.getLikedPosts().remove(post);
            post.getLikedBy().remove(user);
            userRepository.save(user);
            return new LikeStatusDto(post.getLikedBy().size(), false);
        }

        user.getLikedPosts().add(post);
        post.getLikedBy().add(user);

        List<Tag> topPostTags = post.getPostTags().stream()
            .limit(TAGS_TO_PROCESS)
            .map(PostTag::getTag)
            .toList();

        List<UserTag> userTags = user.getUserTags();

        for (Tag tag : topPostTags) {
            Optional<UserTag> existingTagOpt = userTags.stream()
                .filter(ut -> ut.getTag().equals(tag))
                .findFirst();

            if (existingTagOpt.isPresent()) {
                UserTag existingTag = existingTagOpt.get();
                if (existingTag.getHidden() && existingTag.getCounter() < MAX_COUNTER) {
                    existingTag.setCounter(existingTag.getCounter() + 1);
                }
            } else {
                long currentHiddenTagCount = userTags.stream().filter(UserTag::getHidden).count();

                if (currentHiddenTagCount < MAX_HIDDEN_TAGS) {
                    UserTag newUt = new UserTag();
                    newUt.setTag(tag);
                    newUt.setUser(user);
                    newUt.setHidden(true);
                    newUt.setCounter(1);
                    userTags.add(newUt);
                } else {
                    UserTag weakestTag = userTags.stream()
                        .filter(UserTag::getHidden)
                        .min(Comparator.comparingInt(UserTag::getCounter)
                            .thenComparing(UserTag::getLastUpdated, Comparator.nullsLast(Comparator.naturalOrder())))
                        .orElse(null);

                    if (weakestTag != null) {
                        weakestTag.setCounter(weakestTag.getCounter() - 1);

                        if (weakestTag.getCounter() <= 1) {
                            userTags.remove(weakestTag);

                            UserTag newUt = new UserTag();
                            newUt.setTag(tag);
                            newUt.setUser(user);
                            newUt.setHidden(true);
                            newUt.setCounter(1);
                            newUt.setLastUpdated(OffsetDateTime.now());
                            userTags.add(newUt);
                        }
                    }
                }
            }
        }

        userRepository.save(user);
        boolean nowLiked = user.getLikedPosts().contains(post);
        return new LikeStatusDto(post.getLikedBy().size(), nowLiked);
    }
}