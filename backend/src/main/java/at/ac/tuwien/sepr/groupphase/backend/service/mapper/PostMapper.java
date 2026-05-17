package at.ac.tuwien.sepr.groupphase.backend.service.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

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
}