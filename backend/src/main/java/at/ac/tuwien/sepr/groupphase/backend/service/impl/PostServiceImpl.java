package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostSummaryDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PostService;
import at.ac.tuwien.sepr.groupphase.backend.service.mapper.PostMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PostRepository postRepository;
    private final ApplicationUserRepository userRepository;
    private final ImgBbRepository imgBbRepository;
    private final PostMapper postMapper;

    public PostServiceImpl(PostRepository postRepository,
                           ApplicationUserRepository userRepository,
                           ImgBbRepository imgBbRepository,
                           PostMapper postMapper) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.imgBbRepository = imgBbRepository;
        this.postMapper = postMapper;
    }

    @Override
    @Transactional
    public PostSummaryDto createPost(PostCreateDto dto, String username) {
        LOGGER.debug("Creating new post for user: {}", username);

        ApplicationUser author = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = postMapper.postCreateDtoToEntity(dto);
        post.setAuthor(author);

        Image imageMetadata = postMapper.postCreateDtoToImageEntity(dto);

        ImgBbResponse imgBbResponse = imgBbRepository.save(dto.image());

        imageMetadata.setImageUrl(imgBbResponse.data().url());
        imageMetadata.setThumbUrl(imgBbResponse.data().thumb().url());

        post.setImage(imageMetadata);

        Post savedPost = postRepository.save(post);

        return new PostSummaryDto(
            savedPost.getId(),
            savedPost.getContent(),
            savedPost.getCreatedAt(),
            savedPost.getImage().getImageUrl(),
            new ArrayList<>() // TODO Empty tags for now, implement tag logic later
        );
    }
}