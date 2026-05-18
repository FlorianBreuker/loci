package at.ac.tuwien.sepr.groupphase.backend.service.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TagDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserMapper {

    private final PasswordEncoder passwordEncoder;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public UserMapper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public ApplicationUser userCreateToEntity(UserCreateDto create) {
        ApplicationUser user = new ApplicationUser();
        user.setEmail(create.email());
        user.setUsername(create.username());
        user.setDisplayName(create.username());
        user.setPassword(passwordEncoder.encode(create.password()));
        user.setMemberSince(LocalDateTime.now());
        user.setBiography(create.biography());

        return user;
    }

    public PreferencesLocationDto userEntityToPreferencesLocationsDto(ApplicationUser applicationUser) {
        List<String> userPreferences = new ArrayList<>();
        List<String> userLocations = new ArrayList<>();
        for (Tag tag : applicationUser.getPreferences()
        ) {
            if (tag.getType() == TagType.CONTENT) {
                userPreferences.add(tag.getName());
            } else {
                userLocations.add(tag.getName());
            }
        }
        LOGGER.debug("userPreferences({})", userPreferences);
        LOGGER.debug("userLocations({})", userLocations);
        return new PreferencesLocationDto(
            userPreferences.toArray(new String[0]),
            userLocations.toArray(new String[0])
        );
    }

    public UserProfileDto userEntityToUserProfileDto(ApplicationUser applicationUser) {
        List<TagDetailDto> userPreferences = new ArrayList<>();
        for (Tag tag : applicationUser.getPreferences()
        ) {
            userPreferences.add(new TagDetailDto(tag.getName(), tag.getType()));
        }


        List<PostSummaryDto> postSummaries = new ArrayList<>();
        for (var post : applicationUser.getPosts()) {
            List<String> tagNames = new ArrayList<>();

            for (var postTag : post.getPostTags()) {
                tagNames.add(postTag.getTag().getName());
            }

            var image = post.getImage();
            String imageUrl = image != null ? image.getImageUrl() : null;
            Double latitude = image != null ? image.getLatitude() : null;
            Double longitude = image != null ? image.getLongitude() : null;

            postSummaries.add(new PostSummaryDto(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                imageUrl,
                tagNames,
                latitude,
                longitude
            ));
        }

        return new UserProfileDto(
            applicationUser.getId(),
            applicationUser.getUsername(),
            applicationUser.getDisplayName(),
            applicationUser.getAvatarUrl(),
            applicationUser.getEmail(),
            applicationUser.getDateOfBirth(),
            applicationUser.getMemberSince(),
            applicationUser.getBiography(),
            applicationUser.getIsAdmin(),
            applicationUser.getIsBanned(),
            userPreferences,
            postSummaries
        );
    }
}
