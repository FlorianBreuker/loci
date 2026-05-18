package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.PostTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CollectionRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NotificationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostTagRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Profile("generateData")
@Component
public class DataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int POST_COUNT = 30;
    private static final Random random = new Random(187L);

    private final String[] contents = {
        "Just enjoyed a beautiful sunset in the mountains! #nature",
        "The architecture in this city is absolutely stunning.",
        "Pro tip: Always bring a backup battery when shooting film.",
        "Testing out the new macro lens today. The detail is insane.",
        "Golden hour hits differently in the autumn.",
        "Street photography in Vienna is a dream come true."
    };

    private final String[] cameras = {
        "Sony A7IV", "Canon EOS R5", "Fujifilm X-T4", "Nikon Z6 II", "iPhone 15 Pro"
    };
    private final ApplicationUserRepository userRepository;
    private final CollectionRepository collectionRepository;
    private final CommentRepository commentRepository;
    private final ImageRepository imageRepository;
    private final NotificationRepository notificationRepository;
    private final PostRepository postRepository;
    private final PostTagRepository postTagRepository;
    private final TagRepository tagRepository;
    private final PasswordEncoder passwordEncoder;

    public DataGenerator(
        ApplicationUserRepository userRepository,
        CollectionRepository collectionRepository,
        CommentRepository commentRepository,
        ImageRepository imageRepository,
        NotificationRepository notificationRepository,
        PostRepository postRepository,
        PostTagRepository postTagRepository,
        TagRepository tagRepository,
        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.collectionRepository = collectionRepository;
        this.commentRepository = commentRepository;
        this.imageRepository = imageRepository;
        this.notificationRepository = notificationRepository;
        this.postRepository = postRepository;
        this.postTagRepository = postTagRepository;
        this.tagRepository = tagRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    private void generateData() {
        if (userRepository.count() > 0) {
            LOGGER.debug("Test data already generated, skipping.");
            return;
        }

        LOGGER.debug("Starting comprehensive test data generation...");

        List<Tag> tags = generateTags();
        List<ApplicationUser> users = generateUsers(tags);

        List<Post> posts = generatePostsImagesAndTags(users, tags);

        LOGGER.debug("Test data generation completed successfully.");
    }

    private List<Tag> generateTags() {
        List<Tag> persistedTags = new ArrayList<>();

        if (!tagRepository.findAll().isEmpty()) {
            LOGGER.debug("Tags already generated");
            return persistedTags;
        }

        LOGGER.debug("Generating tag entries...");

        List<String> genres = List.of(
            "Landscape", "Portrait", "StreetPhotography", "Wildlife",
            "Macro", "Astro", "Architecture", "Fashion", "Sports", "Documentary",
            "StillLife", "Wedding", "Event", "Food", "Underwater", "FineArt",
            "Minimalist", "Surrealism", "Abstract", "LongExposure");
        List<String> light = List.of(
            "GoldenHour", "BlueHour", "Sunset", "Sunrise", "Night", "HighKey",
            "LowKey", "Silhouette", "Backlit", "NaturalLight", "StudioLight", "Flash",
            "Neon", "Overcast", "Moody");
        List<String> subject = List.of(
            "Animals", "Birds", "Insects", "Flowers", "Trees", "People",
            "Children", "Travel", "Transport", "Cars", "Aviation", "Trains", "Music",
            "Concert", "Festival", "Texture", "Patterns", "Geometry", "Symmetry", "Reflection");
        List<String> format = List.of(
            "BlackAndWhite", "Sepia", "Analog", "Film", "Digital", "Drone",
            "GoPro", "35mm", "MediumFormat", "Vintage", "Cinematic", "Panoramic", "Bokeh", "Candid", "Action");

        persistedTags.addAll(persistListOfTags(genres));
        persistedTags.addAll(persistListOfTags(light));
        persistedTags.addAll(persistListOfTags(subject));
        persistedTags.addAll(persistListOfTags(format));

        return persistedTags;
    }

    private List<ApplicationUser> generateUsers(List<Tag> existingTags) {
        List<ApplicationUser> persistedUsers = new ArrayList<>();

        if (!userRepository.findAll().isEmpty()) {
            LOGGER.debug("Users already generated");
            return persistedUsers;
        }

        LOGGER.debug("Generating user entries...");

        String defaultEncodedPassword = passwordEncoder.encode("password");

        List<String> adminNames = List.of("mod", "admin", "root");
        for (String name : adminNames) {
            ApplicationUser user = new ApplicationUser();
            user.setUsername(name);
            user.setDisplayName(name);
            user.setEmail(name + "@loci.com");
            user.setPassword(defaultEncodedPassword);
            user.setIsAdmin(true);
            user.setIsBanned(false);
            user.setMemberSince(LocalDateTime.now());

            LOGGER.debug("Saving admin user: {}", user.getUsername());
            userRepository.save(user);
            persistedUsers.add(user);
        }

        List<String> nonAdminNames = List.of("user1", "user2", "user3");
        for (String name : nonAdminNames) {
            ApplicationUser user = new ApplicationUser();
            user.setUsername(name);
            user.setDisplayName(name);
            user.setEmail(name + "@loci.com");
            user.setPassword(defaultEncodedPassword);
            user.setIsAdmin(false);
            user.setIsBanned(false);
            user.setMemberSince(LocalDateTime.now());
            for (ApplicationUser persistedUser : persistedUsers) {
                user.addFollowing(persistedUser);
            }

            Collections.shuffle(existingTags, random);
            List<Tag> randomTags = existingTags.stream()
                .limit(15)
                .toList();
            user.setPreferences(randomTags);

            LOGGER.debug("Saving non-admin user: {}", user.getUsername());
            userRepository.save(user);
            persistedUsers.add(user);
        }

        return persistedUsers;
    }

    public List<Post> generatePostsImagesAndTags(List<ApplicationUser> existingUsers, List<Tag> existingTags) {
        List<Post> persistedPosts = new ArrayList<>();

        if (!postRepository.findAll().isEmpty()) {
            LOGGER.debug("Posts already generated");
            return persistedPosts;
        }

        ApplicationUser user1 = existingUsers.stream()
            .filter(u -> "user1".equals(u.getUsername()))
            .findFirst()
            .orElse(null);

        for (int i = 0; i < POST_COUNT; i++) {
            Post post = new Post();

            post.setContent(contents[random.nextInt(contents.length)]);
            post.setCreatedAt(OffsetDateTime.now().minusDays(random.nextInt(14)));

            ApplicationUser author = existingUsers.get(random.nextInt(existingUsers.size()));
            post.setAuthor(author);

            Image image = generateImage(post, i);
            post.setImage(image);

            int numberOfTags = random.nextInt(8) + 4;

            //gaurantee matching tags
            List<Tag> tagsForThisPost = new ArrayList<>();
            if (user1 != null && i < 15 && !user1.getPreferences().isEmpty()) {
                List<Tag> user1Prefs = new ArrayList<>(user1.getPreferences());
                Collections.shuffle(user1Prefs, random);

                int guaranteedMatches = (i % 5) + 1;
                tagsForThisPost.addAll(user1Prefs.stream().limit(guaranteedMatches).toList());
            }

            //random tags
            List<Tag> shuffledTags = new ArrayList<>(existingTags);
            Collections.shuffle(shuffledTags, random);

            for (Tag tag : shuffledTags) {
                if (tagsForThisPost.size() >= numberOfTags) {
                    break;
                }
                if (!tagsForThisPost.contains(tag)) {
                    tagsForThisPost.add(tag);
                }
            }
            List<PostTag> postTags = new ArrayList<>();

            for (Tag tag : tagsForThisPost) {
                PostTag postTag = new PostTag();
                postTag.setPost(post);
                postTag.setTag(tag);
                postTags.add(postTag);
            }

            post.setPostTags(postTags);

            postRepository.save(post);
            persistedPosts.add(post);
        }
        return persistedPosts;
    }

    private Image generateImage(Post post, int index) {
        Image img = new Image();

        img.setImageUrl("https://picsum.photos/id/" + (10 + index) + "/1200/800");
        img.setMediumUrl("https://picsum.photos/id/" + (10 + index) + "/1200/800");
        img.setThumbUrl("https://picsum.photos/id/" + (10 + index) + "/1200/800");

        img.setCamera(cameras[random.nextInt(cameras.length)]);
        img.setIso(new int[]{100, 200, 400, 800, 1600, 3200}[random.nextInt(6)]);

        double rawAperture = 1.8 + (random.nextDouble() * 9.2);
        img.setAperture(Math.round(rawAperture * 10.0) / 10.0);

        img.setFocalLength(new double[]{24.0, 35.0, 50.0, 85.0, 200.0}[random.nextInt(5)]);
        img.setShutterSpeed(new double[]{1 / 60.0, 1 / 125.0, 1 / 250.0, 1 / 500.0, 1 / 1000.0}[random.nextInt(5)]);

        img.setLocationAccuracy(LocationAccuracy.values()[random.nextInt(LocationAccuracy.values().length)]);

        if (!img.getLocationAccuracy().equals(LocationAccuracy.HIDDEN)) {
            img.setLatitude(46.37 + (random.nextDouble() * 2.65));
            img.setLongitude(9.53 + (random.nextDouble() * 7.63));
        }

        img.setCreatedAt(post.getCreatedAt());

        img.setPost(post);
        return img;
    }

    private List<Tag> persistListOfTags(List<String> tags) {
        List<Tag> persistedTags = new ArrayList<>();
        for (String name : tags) {
            Tag tag = new Tag();
            tag.setName(name);
            tag.setType(TagType.CONTENT);
            tagRepository.save(tag);
            persistedTags.add(tag);
        }

        return persistedTags;
    }
}
