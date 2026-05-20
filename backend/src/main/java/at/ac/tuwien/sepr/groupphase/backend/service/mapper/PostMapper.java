package at.ac.tuwien.sepr.groupphase.backend.service.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostDetailedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class PostMapper {

    public Post postCreateDtoToEntity(PostCreateDto dto) {
        Post post = new Post();
        post.setContent(dto.content());
        post.setAdvertiser(dto.advertiser());
        post.setCreatedAt(OffsetDateTime.now());
        return post;
    }

    public Image postCreateDtoToImageEntity(PostCreateDto dto) {
        Image image = new Image();
        image.setLongitude(dto.longitude());
        image.setLatitude(dto.latitude());
        image.setIso(dto.iso());
        image.setShutterSpeed(dto.shutterSpeed());
        image.setAperture(dto.aperture());
        image.setFocalLength(dto.focalLength());
        image.setCamera(dto.camera());
        image.setLocationAccuracy(dto.locationAccuracy());
        image.setCreatedAt(OffsetDateTime.now());
        return image;
    }

    public PostSummaryDto postEntityToPostSummaryDto(Post post) {
        return new PostSummaryDto(
            post.getId(),
            post.getContent(),
            post.getCreatedAt(),
            post.getImage().getMediumUrl(),
            post.getImage().getLatitude(),
            post.getImage().getLongitude()
        );
    }

    public PostDetailedDto postEntityToPostDetailedDto(Post post) {
        List<String> existingTags = new ArrayList<>();
        if (post.getPostTags() != null) {
            existingTags = post.getPostTags().stream()
                .map(postTag -> postTag.getTag().getName())
                .toList();
        }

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
            post.getAuthor().getAvatarUrl(),
            existingTags
        );
    }
}