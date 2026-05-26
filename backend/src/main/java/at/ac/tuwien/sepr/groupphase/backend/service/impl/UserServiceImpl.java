package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NetworkUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserPasswordChangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Collection;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import at.ac.tuwien.sepr.groupphase.backend.entity.Notification;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.UserTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserRepository userRepository;
    private final ImgBbRepository imgBbRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final UserMapper userMapper;
    private final UserValidator userValidator;
    private final TagService tagService;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    @Autowired
    public UserServiceImpl(
        ApplicationUserRepository userRepository,
        ImgBbRepository imgBbRepository,
        PasswordEncoder passwordEncoder,
        JwtTokenizer jwtTokenizer,
        UserMapper userMapper,
        UserValidator userValidator,
        TagService tagService,
        PostRepository postRepository, CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.imgBbRepository = imgBbRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.userMapper = userMapper;
        this.userValidator = userValidator;
        this.tagService = tagService;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.debug("Load all user by email");
        try {
            ApplicationUser applicationUser = findApplicationUserByEmail(email);

            List<GrantedAuthority> grantedAuthorities;
            if (applicationUser.getIsAdmin()) {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_ADMIN", "ROLE_USER");
            } else {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_USER");
            }

            return new User(applicationUser.getUsername(),
                applicationUser.getPassword(),
                !applicationUser.getIsBanned(),
                true,
                true,
                !applicationUser.getIsBanned(),
                grantedAuthorities);
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public ApplicationUser findApplicationUserByEmail(String email) {
        LOGGER.debug("Find application user by email");
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NotFoundException("No user found with email: " + email));
    }

    @Override
    public ApplicationUser findApplicationUserByUsername(String username) {
        LOGGER.debug("Find application user by username");
        return userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("No user found with username: " + username));
    }

    @Override
    public String login(UserLoginDto userLoginDto) {
        UserDetails userDetails = loadUserByUsername(userLoginDto.getEmail());
        if (userDetails.isAccountNonExpired() && userDetails.isAccountNonLocked()
            && userDetails.isCredentialsNonExpired()
            && passwordEncoder.matches(userLoginDto.getPassword(), userDetails.getPassword())) {
            List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
            return jwtTokenizer.getAuthToken(userDetails.getUsername(), roles);
        }
        throw new BadCredentialsException("Username or password is incorrect or account is locked");
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileDto> findAll() {
        LOGGER.debug("Find all users");
        List<ApplicationUser> users = userRepository.findAllByOrderByIdDesc();

        List<UserProfileDto> userProfiles = new ArrayList<>();
        for (ApplicationUser user : users) {
            userProfiles.add(userMapper.userEntityToUserProfileDto(user));
        }
        return userProfiles;
    }

    @Override
    @Transactional
    public UserProfileDto create(UserCreateDto userCreateDto) throws ValidationException, ConflictException {
        userValidator.validateForCreate(userCreateDto);

        ApplicationUser newUser = userMapper.userCreateToEntity(userCreateDto);

        List<Tag> userTags = new ArrayList<>();
        if (userCreateDto.locations() != null) {
            for (String location : userCreateDto.locations()) {
                userTags.add(tagService.getOrCreateTag(location, TagType.LOCATION));
            }
        }

        if (userCreateDto.preferences() != null) {
            for (String preference : userCreateDto.preferences()) {
                userTags.add(tagService.getOrCreateTag(preference, TagType.CONTENT));
            }
        }

        List<UserTag> tempUserTags = new ArrayList<>();
        for (Tag tag : userTags) {
            UserTag userTag = new UserTag();
            userTag.setUser(newUser);
            userTag.setTag(tag);
            tempUserTags.add(userTag);
        }
        newUser.setUserTags(tempUserTags);

        if (userCreateDto.avatar() != null && !userCreateDto.avatar().isEmpty()) {
            ImgBbResponse response = imgBbRepository.save(userCreateDto.avatar());
            newUser.setAvatarUrl(response.data().thumb().url());
        }

        userRepository.save(newUser);
        return userMapper.userEntityToUserProfileDto(newUser);
    }

    @Override
    @Transactional
    public UserProfileDetailDto getUserProfile(String currentUsername, String targetUsername) throws NotFoundException {
        LOGGER.debug("getUserProfile(currentUsername: {}, targetUsername: {})", currentUsername, targetUsername);

        ApplicationUser targetUser = userRepository.findByUsernameIgnoreCase(targetUsername)
            .orElseThrow(() -> new NotFoundException("User with username '" + targetUsername + "' not found"));

        Boolean isFollowing = false;
        if (currentUsername != null) {
            isFollowing = targetUser.getFollowers().stream()
                .anyMatch(follower -> follower.getUsername().equalsIgnoreCase(currentUsername));
        }

        List<PostSummaryDto> recentPosts = targetUser.getPosts().stream()
            .filter(p -> p.getImage() != null)
            .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
            .map(p -> new PostSummaryDto(
                p.getId(),
                p.getContent(),
                p.getCreatedAt(),
                p.getImage().getMediumUrl(),
                p.getImage().getLatitude(),
                p.getImage().getLongitude()
            ))
            .collect(Collectors.toList());

        return new UserProfileDetailDto(
            targetUser.getUsername(),
            targetUser.getDisplayName(),
            targetUser.getAvatarUrl(),
            targetUser.getBiography(),
            targetUser.getPosts().size(),
            targetUser.getFollowers().size(),
            targetUser.getFollowing().size(),
            isFollowing,
            targetUser.getIsBanned(),
            recentPosts
        );
    }

    @Override
    @Transactional
    public PreferencesLocationDto getPreferencesLocations(String username) {
        LOGGER.debug("getPreferencesLocations({})", username);

        ApplicationUser user = findApplicationUserByUsername(username);

        return userMapper.userEntityToPreferencesLocationsDto(user);
    }

    // Created with AI-support
    @Override
    @Transactional
    public void changePassword(String username, UserPasswordChangeDto userPasswordChangeDto)
        throws ValidationException, ConflictException {
        LOGGER.debug("changePassword({})", username);
        ApplicationUser user = findApplicationUserByUsername(username);
        userValidator.validateForPasswordChange(user, userPasswordChangeDto.currentPassword(),
            userPasswordChangeDto.newPassword());

        user.setPassword(passwordEncoder.encode(userPasswordChangeDto.newPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public UserProfileDto updateProfile(String username, UserProfileUpdateDto userProfileUpdateDto) throws ValidationException {
        LOGGER.debug("updateProfile({})", username);
        LOGGER.debug("Data({})", userProfileUpdateDto);
        userValidator.validateForUpdate(userProfileUpdateDto);
        ApplicationUser user = findApplicationUserByUsername(username);

        if (userProfileUpdateDto.displayName() != null) {
            String displayName = userProfileUpdateDto.displayName().trim();
            user.setDisplayName(displayName.isBlank() ? user.getUsername() : displayName);
        }

        if (userProfileUpdateDto.avatar() != null && !userProfileUpdateDto.avatar().isEmpty()) {
            ImgBbResponse response = imgBbRepository.save(userProfileUpdateDto.avatar());
            user.setAvatarUrl(response.data().thumb().url());
        }

        if (userProfileUpdateDto.biography() != null) {
            String biography = userProfileUpdateDto.biography().trim();
            user.setBiography(biography);
        }

        List<Tag> tags = new ArrayList<>();
        if (userProfileUpdateDto.locations() != null) {
            for (String location : userProfileUpdateDto.locations()) {
                tags.add(tagService.getOrCreateTag(location, TagType.LOCATION));
            }
        }

        if (userProfileUpdateDto.preferences() != null) {
            for (String preference : userProfileUpdateDto.preferences()) {
                tags.add(tagService.getOrCreateTag(preference, TagType.CONTENT));
            }
        }

        LOGGER.debug("updateProfile usertags({})", tags);
        if (userProfileUpdateDto.locations() != null && userProfileUpdateDto.preferences() != null) {
            applyUserTags(user, tags);
        }

        userRepository.save(user);
        return userMapper.userEntityToUserProfileDto(user);
    }

    @Override
    @Transactional
    public void deleteProfile(String username) {
        LOGGER.debug("deleteProfile({})", username);

        ApplicationUser user = findApplicationUserByUsername(username);

        for (ApplicationUser followed : new ArrayList<>(user.getFollowing())) {
            user.removeFollowing(followed);
        }

        for (ApplicationUser follower : new ArrayList<>(user.getFollowers())) {
            follower.removeFollowing(user);
        }

        for (Post post : new ArrayList<>(user.getPosts())) {
            for (ApplicationUser likedBy : new ArrayList<>(post.getLikedBy())) {
                likedBy.getLikedPosts().remove(post);
            }

            for (Collection collection : new ArrayList<>(post.getCollections())) {
                collection.removePost(post);
            }
        }

        for (Notification notification : new ArrayList<>(user.getTriggeredNotifications())) {
            notification.setActor(null);
        }

        user.getLikedPosts().clear();
        user.getUserTags().clear();

        userRepository.delete(user);
    }

    // --- US37: Follow / Unfollow ---

    @Override
    @Transactional
    public void followUser(String currentUsername, String targetUsername) throws NotFoundException, ConflictException {
        LOGGER.debug("followUser(currentUsername: {}, targetUsername: {})", currentUsername, targetUsername);

        if (currentUsername.equalsIgnoreCase(targetUsername)) {
            throw new ConflictException("Conflict", List.of("Users cannot follow themselves."));
        }

        ApplicationUser currentUser = findApplicationUserByUsername(currentUsername);
        ApplicationUser targetUser = findApplicationUserByUsername(targetUsername);

        boolean alreadyFollowing = currentUser.getFollowing().stream()
            .anyMatch(u -> u.getUsername().equalsIgnoreCase(targetUsername));

        if (alreadyFollowing) {
            throw new ConflictException("Conflict", List.of("User is already following this profile."));
        }

        currentUser.addFollowing(targetUser);
        userRepository.save(currentUser);
    }

    @Override
    @Transactional
    public void unfollowUser(String currentUsername, String targetUsername) throws NotFoundException, ConflictException {
        LOGGER.debug("unfollowUser(currentUsername: {}, targetUsername: {})", currentUsername, targetUsername);

        ApplicationUser currentUser = findApplicationUserByUsername(currentUsername);
        ApplicationUser targetUser = findApplicationUserByUsername(targetUsername);

        boolean alreadyFollowing = currentUser.getFollowing().stream()
            .anyMatch(u -> u.getUsername().equalsIgnoreCase(targetUsername));

        if (!alreadyFollowing) {
            throw new ConflictException("Conflict", List.of("User is not currently following this profile."));
        }

        currentUser.removeFollowing(targetUser);
        userRepository.save(currentUser);
    }

    // --- US38: Network Lists ---

    @Override
    @Transactional(readOnly = true)
    public List<NetworkUserDto> getFollowers(String username) throws NotFoundException {
        LOGGER.info("getFollowers(username: {})", username);
        LOGGER.debug("Validating existence of user '{}' before fetching followers", username);

        userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("No user found with username: " + username));

        List<NetworkUserDto> followers = userRepository.findFollowersByUsername(username).stream()
            .map(u -> new NetworkUserDto(u.getUsername(), u.getDisplayName(), u.getAvatarUrl()))
            .collect(Collectors.toList());

        LOGGER.debug("Found {} follower(s) for user '{}'", followers.size(), username);
        return followers;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NetworkUserDto> getFollowing(String username) throws NotFoundException {
        LOGGER.info("getFollowing(username: {})", username);
        LOGGER.debug("Validating existence of user '{}' before fetching following list", username);

        userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("No user found with username: " + username));

        List<NetworkUserDto> following = userRepository.findFollowingByUsername(username).stream()
            .map(u -> new NetworkUserDto(u.getUsername(), u.getDisplayName(), u.getAvatarUrl()))
            .collect(Collectors.toList());

        LOGGER.debug("User '{}' is following {} account(s)", username, following.size());
        return following;
    }

    // --- US40: Map Profile ---

    @Override
    @Transactional(readOnly = true)
    public List<MapPostPinDto> getProfileMapPins(String username) {
        LOGGER.debug("getProfileMapPins({})", username);
        userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("No user found with username: " + username));
        return postRepository.findMapPinsByUsername(username, LocationAccuracy.HIDDEN);
    }

    private void applyUserTags(ApplicationUser user, List<Tag> tags) {
        for (UserTag tag : new ArrayList<>(user.getUserTags())) {
            user.removeUserTag(tag);
        }

        for (Tag tag : tags) {
            UserTag existingUserTag = user.getUserTags().stream()
                .filter(ut -> ut.getTag().equals(tag))
                .findFirst()
                .orElse(null);

            if (existingUserTag != null) {
                existingUserTag.setHidden(false);
            } else {
                UserTag userTag = new UserTag();
                userTag.setTag(tag);
                userTag.setUser(user);
                userTag.setHidden(false);
                user.addUserTag(userTag);
            }
        }
    }

    @Override
    @Transactional
    public void setBanOfUser(String username, boolean banned) throws ConflictException {
        LOGGER.trace("setBanOfUser({}) to {}", username, banned);
        ApplicationUser user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("No user found with username: " + username));
        if (banned && user.getIsAdmin()) {
            throw new ConflictException("Conflict", List.of("Admin users cannot be banned."));
        }
        if (banned) {
            deleteAllPostsOfUser(user);
            postRepository.flush();
            deleteAllCommentsOfUser(user);
        }

        user.setIsBanned(banned);
    }

    private void deleteAllPostsOfUser(ApplicationUser user) {
        for (Post post : new ArrayList<>(user.getPosts())) {
            for (ApplicationUser likedBy : new ArrayList<>(post.getLikedBy())) {
                likedBy.getLikedPosts().remove(post);
            }

            for (Collection collection : new ArrayList<>(post.getCollections())) {
                collection.removePost(post);
            }

            for (Collection collection : new ArrayList<>(post.getCollections())) {
                collection.removePost(post);
            }
            post.getCollections().clear();

            user.getPosts().remove(post);
            postRepository.delete(post);
        }
    }

    private void deleteAllCommentsOfUser(ApplicationUser user) {
        for (Comment comment : new ArrayList<>(user.getComments())) {
            if (comment.getParent() != null) {
                comment.getParent().getReplies().remove(comment);
            } else {
                comment.getPost().getComments().remove(comment);
            }

            user.getComments().remove(comment);
            commentRepository.delete(comment);
        }
    }
}