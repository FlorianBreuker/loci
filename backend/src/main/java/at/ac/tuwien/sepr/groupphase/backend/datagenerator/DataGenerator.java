package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.Post;
import at.ac.tuwien.sepr.groupphase.backend.entity.PostTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.UserTag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PostTagRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import at.ac.tuwien.sepr.groupphase.backend.repository.CommentRepository;
import at.ac.tuwien.sepr.groupphase.backend.entity.Comment;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Created with AI-Support
@Profile("generateData")
@Component
public class DataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final Random random = new Random(187L);

    private final ApplicationUserRepository userRepository;
    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;
    private final TagService tagService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataGenerator(
        ApplicationUserRepository userRepository,
        ImageRepository imageRepository,
        PostRepository postRepository,
        PostTagRepository postTagRepository,
        TagRepository tagRepository, CommentRepository commentRepository,
        PasswordEncoder passwordEncoder, TagService tagService) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
        this.tagService = tagService;
    }

    @PostConstruct
    private void generateData() {
        if (userRepository.count() > 0) {
            LOGGER.debug("Test data already generated, skipping.");
            return;
        }

        LOGGER.debug("Starting comprehensive test data generation...");

        List<Tag> tags = tagRepository.count() == 0 ? generateTags() : tagRepository.findAll();
        List<ApplicationUser> users = userRepository.count() == 0 ? generateUsers(tags) : userRepository.findAllWithFollowing();

        ensureFeedUserPresentation(users);
        ensureFeedRelations(users);

        try {
            generatePostsFromTestData(users);
        } catch (ValidationException e) {
            throw new RuntimeException(e);
        }

        List<Post> posts = postRepository.findAll();
        generateLikesAndComments(users, posts);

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
        //TODO fragen wie das mit den locations gehandhabt werden soll
        List<String> europeLocations = List.of(
            "AmalfiCoast", "Amsterdam", "Athens", "Barcelona", "Berlin", "Brussels",
            "Budapest", "CanaryIslands", "CinqueTerre", "Cologne", "Copenhagen", "Dolomites",
            "Dubrovnik", "Dublin", "Edinburgh", "FaroeIslands", "Florence", "Frankfurt",
            "Granada", "Hamburg", "Ibiza", "Iceland", "Krakow", "LakeComo",
            "Lisbon", "Ljubljana", "London", "Lyon", "Madeira", "Madrid",
            "Mallorca", "Marseille", "Milan", "Munich", "Mykonos", "Nice",
            "Normandy", "NorwegianFjords", "Oslo", "Paris", "Porto", "Prague",
            "Provence", "Reykjavik", "Rome", "Salzburg", "Santorini", "ScottishHighlands",
            "Seville", "Split", "Stockholm", "SwissAlps", "Tuscany", "Valencia",
            "Venice", "Vienna", "Warsaw", "Zurich"
        );

        List<String> northAmericaLocations = List.of(
            "Banff", "Boston", "Chicago", "GrandCanyon", "Havana", "LosAngeles",
            "MexicoCity", "Miami", "Montreal", "NewYork", "RockyMountains", "SanFrancisco",
            "Seattle", "Toronto", "Vancouver", "WashingtonDC", "Yellowstone", "Yosemite"
        );

        List<String> southAmericaLocations = List.of(
            "Bogota", "BuenosAires", "Cartagena", "Cusco", "Lima", "MachuPicchu",
            "Patagonia", "RioDeJaneiro", "Santiago"
        );

        List<String> asiaLocations = List.of(
            "Bali", "Bangkok", "Beijing", "Busan", "ChiangMai", "Delhi",
            "Doha", "Dubai", "Hanoi", "HoChiMinhCity", "HongKong", "Istanbul",
            "Jakarta", "Jerusalem", "KualaLumpur", "Kyoto", "Manila", "Mumbai",
            "Osaka", "Petra", "Seoul", "Shanghai", "Singapore", "Taipei",
            "Tokyo"
        );

        List<String> africaLocations = List.of(
            "Cairo", "CapeTown", "Casablanca", "Johannesburg", "Marrakesh", "Nairobi",
            "SaharaDesert", "Serengeti", "Zanzibar"
        );

        List<String> oceaniaLocations = List.of(
            "Auckland", "Melbourne", "Queenstown", "Sydney", "Wellington"
        );
        // Adding genres to the DataBase
        persistedTags.addAll(persistListOfTags(genres, TagType.CONTENT));
        persistedTags.addAll(persistListOfTags(light, TagType.CONTENT));
        persistedTags.addAll(persistListOfTags(subject, TagType.CONTENT));
        persistedTags.addAll(persistListOfTags(format, TagType.CONTENT));
        // Adding locations to the DataBase
        persistedTags.addAll(persistListOfTags(europeLocations, TagType.LOCATION));
        persistedTags.addAll(persistListOfTags(northAmericaLocations, TagType.LOCATION));
        persistedTags.addAll(persistListOfTags(southAmericaLocations, TagType.LOCATION));
        persistedTags.addAll(persistListOfTags(asiaLocations, TagType.LOCATION));
        persistedTags.addAll(persistListOfTags(africaLocations, TagType.LOCATION));
        persistedTags.addAll(persistListOfTags(oceaniaLocations, TagType.LOCATION));

        return persistedTags;
    }

    private List<ApplicationUser> generateUsers(List<Tag> existingTags) {
        List<ApplicationUser> persistedUsers = new ArrayList<>();

        String[] biographies = {
            "@User3. Just a passionate photographer capturing the beauty of everyday life. 📸✨",
            "Travel enthusiast, coffee lover, and amateur chef. Always looking for the next adventure! 🌍☕",
            "Digital artist and designer based in ~Vienna. I love experimenting with colors and light.",
            "Exploring the world one city at a time. Minimalist & architecture nerd. 🏢",
            "Nature and ~Bali lover. You'll usually find me hiking in the mountains or walking my dog in ~London.",
            "Documenting my journey through #street-photography. Canon EOS R5 user.",
            "Foodie, #tech geek, and aspiring full-stack developer. Let's connect! 💻",
            "Finding art in the ordinary. Capturing moments that tell a story.",
            "I write code by day and take photos by night. #Cyberpunk aesthetics enthusiast. ~Berlin",
            "Living life to the fullest. Here to share my favorite moments and discover new inspirations."
        };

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
            user.setBiography(biographies[random.nextInt(biographies.length)]);
            user.setMemberSince(LocalDateTime.now());

            LOGGER.debug("Saving admin user: {}", user.getUsername());
            userRepository.save(user);
            persistedUsers.add(user);
        }

        List<String> nonAdminNames = List.of(
            "user1",
            "user2",
            "user3",
            "user4",
            "user5",
            "user6",
            "user7",
            "user8",
            "user9",
            "user10"
        );
        for (String name : nonAdminNames) {
            ApplicationUser user = new ApplicationUser();
            user.setUsername(name);
            user.setDisplayName(name);
            user.setEmail(name + "@loci.com");
            user.setPassword(defaultEncodedPassword);
            user.setIsAdmin(false);
            user.setIsBanned(false);
            user.setBiography(biographies[random.nextInt(biographies.length)]);
            user.setMemberSince(LocalDateTime.now());

            Collections.shuffle(existingTags, random);
            List<Tag> randomTags = existingTags.stream()
                .limit(10)
                .toList();

            for (Tag tag : randomTags) {
                UserTag userTag = new UserTag();
                userTag.setTag(tag);
                userTag.setUser(user);
                userTag.setHidden(false);
                user.addUserTag(userTag);
            }

            Collections.shuffle(existingTags, random);
            List<Tag> randomHiddenTags = existingTags.stream()
                .limit(10)
                .toList();

            for (Tag tag : randomHiddenTags) {
                UserTag userTag = new UserTag();
                userTag.setTag(tag);
                userTag.setUser(user);
                userTag.setHidden(true);
                user.addUserTag(userTag);
            }

            LOGGER.debug("Saving non-admin user: {}", user.getUsername());
            userRepository.save(user);
            persistedUsers.add(user);
        }

        return persistedUsers;
    }

    private void ensureFeedRelations(List<ApplicationUser> users) {
        if (users.size() < 2) {
            return;
        }

        List<ApplicationUser> admins = users.stream()
            .filter(ApplicationUser::getIsAdmin)
            .toList();

        boolean changed = false;
        for (int i = 0; i < users.size(); i++) {
            ApplicationUser current = users.get(i);
            
            ApplicationUser target = users.get((i + 1) % users.size());
            boolean alreadyFollowingTarget = current.getFollowing().stream()
                .anyMatch(f -> f.getUsername().equalsIgnoreCase(target.getUsername()));

            if (!alreadyFollowingTarget && !current.getUsername().equalsIgnoreCase(target.getUsername())) {
                current.getFollowing().add(target);
                changed = true;
            }

            for (ApplicationUser admin : admins) {
                if (!current.getUsername().equalsIgnoreCase(admin.getUsername())) {
                    boolean alreadyFollowingAdmin = current.getFollowing().stream()
                        .anyMatch(f -> f.getUsername().equalsIgnoreCase(admin.getUsername()));

                    if (!alreadyFollowingAdmin) {
                        current.getFollowing().add(admin);
                        changed = true;
                    }
                }
            }
        }

        if (changed) {
            userRepository.saveAll(users);
        }
    }

    private void ensureFeedUserPresentation(List<ApplicationUser> users) {
        boolean changed = false;
        for (ApplicationUser user : users) {
            String username = user.getUsername() == null ? "" : user.getUsername().trim().toLowerCase();

            if ("user1".equals(username)) {
                changed |= applyPresentation(user, "Lena Berg", "https://i.pravatar.cc/256?img=47");
            } else if ("user2".equals(username)) {
                changed |= applyPresentation(user, "Noah Falk", "https://i.pravatar.cc/256?img=12");
            } else if ("user3".equals(username)) {
                changed |= applyPresentation(user, "Mia Winter", "https://i.pravatar.cc/256?img=32");
            } else if ("user4".equals(username)) {
                changed |= applyPresentation(user, "Jonas Stein", "https://i.pravatar.cc/256?img=21");
            } else if ("user5".equals(username)) {
                changed |= applyPresentation(user, "Paula Kern", "https://i.pravatar.cc/256?img=29");
            } else if ("user6".equals(username)) {
                changed |= applyPresentation(user, "Lea Gruber", "https://i.pravatar.cc/256?img=53");
            } else if ("user7".equals(username)) {
                changed |= applyPresentation(user, "Tobias Reiter", "https://i.pravatar.cc/256?img=61");
            } else if ("user8".equals(username)) {
                changed |= applyPresentation(user, "Hannah Wolf", "https://i.pravatar.cc/256?img=38");
            } else if ("user9".equals(username)) {
                changed |= applyPresentation(user, "Emil Fuchs", "https://i.pravatar.cc/256?img=44");
            } else if ("user10".equals(username)) {
                changed |= applyPresentation(user, "Sophie Leitner", "https://i.pravatar.cc/256?img=57");
            } else if ("admin".equals(username)) {
                changed |= applyPresentation(user, "Admin Team", "https://i.pravatar.cc/256?img=5");
            } else if ("mod".equals(username)) {
                changed |= applyPresentation(user, "Moderator", "https://i.pravatar.cc/256?img=15");
            } else if ("root".equals(username)) {
                changed |= applyPresentation(user, "Root User", "https://i.pravatar.cc/256?img=8");
            }
        }

        if (changed) {
            userRepository.saveAll(users);
        }
    }

    private boolean applyPresentation(ApplicationUser user, String displayName, String avatarUrl) {
        boolean changed = false;
        if (user.getDisplayName() == null || user.getDisplayName().isBlank()) {
            user.setDisplayName(displayName);
            changed = true;
        }
        if (user.getAvatarUrl() == null || user.getAvatarUrl().isBlank()) {
            user.setAvatarUrl(avatarUrl);
            changed = true;
        }
        return changed;
    }

    public void generatePostsFromTestData(List<ApplicationUser> existingUsers) throws ValidationException {
        if (postRepository.count() > 0) {
            LOGGER.debug("Posts already generated.");
            return;
        }

        List<TestDataJson> jsonData = loadJsonData();
        if (jsonData.isEmpty()) {
            LOGGER.warn("No JSON data found. Skipping post generation.");
            return;
        }

        int recentSeedCount = Math.min(20, jsonData.size());

        for (int i = 0; i < jsonData.size(); i++) {
            TestDataJson data = jsonData.get(i);
            Post post = new Post();

            String description = data.description() != null ? data.description() : "Check out this photo!";
            post.setContent(description.substring(0, Math.min(description.length(), 255)));
            post.setCreatedAt(generateCreatedAt(i, recentSeedCount));
            post.setAuthor(existingUsers.get(random.nextInt(existingUsers.size())));

            Image image = mapImage(data, post);
            post.setImage(image);

            List<PostTag> postTags = new ArrayList<>();
            List<Tag> resolvedTags = resolveTags(data).stream().distinct().toList();

            for (Tag tag : resolvedTags) {
                PostTag postTag = new PostTag();
                postTag.setPost(post);
                postTag.setTag(tag);
                postTag.setGenerated(true);
                postTags.add(postTag);
            }
            post.setPostTags(postTags);

            postRepository.save(post);
        }
        LOGGER.debug("Generated {} posts from JSON data.", jsonData.size());
    }

    private Image mapImage(TestDataJson data, Post post) {
        Image img = new Image();
        img.setImageUrl(data.imageUrl());
        img.setMediumUrl(data.mediumUrl());
        img.setThumbUrl(data.thumbUrl());

        if (data.exif() != null) {
            img.setCamera(data.exif().model());
            img.setIso(data.exif().iso() != null ? data.exif().iso() : 100);
            img.setAperture(data.exif().aperture() != null ? data.exif().aperture() : 0.0);
            img.setFocalLength(data.exif().focalLength() != null ? data.exif().focalLength() : 0.0);
            img.setShutterSpeed(data.exif().exposureTime() != null ? data.exif().exposureTime() : 0.0);

            Double lat = data.exif().latitude();
            Double lon = data.exif().longitude();
            if (lat != null && lon != null && (lat != 0.0 || lon != 0.0)) {
                img.setLatitude(lat);
                img.setLongitude(lon);
                img.setLocationAccuracy(LocationAccuracy.PRECISE);
            } else {
                img.setLocationAccuracy(LocationAccuracy.HIDDEN);
            }
        } else {
            img.setLocationAccuracy(LocationAccuracy.HIDDEN);
        }

        img.setCreatedAt(post.getCreatedAt());
        img.setPost(post);
        return img;
    }

    private List<Tag> resolveTags(TestDataJson data) throws ValidationException {
        List<Tag> result = new ArrayList<>();

        if (data.tags() != null) {
            for (String tagName : data.tags()) {
                result.add(tagService.getOrCreateTag(tagName.trim().replace(" ", "-"), TagType.CONTENT));
            }
        }

        if (data.locationTags() != null) {
            for (String tagName : data.locationTags()) {
                result.add(tagService.getOrCreateTag(tagName.trim().replace(" ", "-"), TagType.LOCATION));
            }
        }

        return result;
    }

    private List<TestDataJson> loadJsonData() {
        try (InputStream is = getClass().getResourceAsStream("/test_data.json")) {
            if (is == null) {
                LOGGER.warn("Could not find /images.json on classpath.");
                return Collections.emptyList();
            }
            return objectMapper.readValue(is, new TypeReference<>() {
            });
        } catch (Exception e) {
            LOGGER.error("Failed to load or parse JSON data", e);
            return Collections.emptyList();
        }
    }

    private OffsetDateTime generateCreatedAt(int index, int recentSeedCount) {
        if (index < recentSeedCount / 2) {
            return OffsetDateTime.now().minusHours(random.nextInt(12));
        }
        if (index < recentSeedCount) {
            return OffsetDateTime.now().minusDays(1).minusHours(random.nextInt(12));
        }
        return OffsetDateTime.now().minusHours(random.nextInt(14 * 24));
    }

    private List<Tag> persistListOfTags(List<String> tags, TagType type) {
        List<Tag> persistedTags = new ArrayList<>();
        for (String name : tags) {
            Tag tag = new Tag();
            tag.setName(name);
            tag.setType(type);
            tagRepository.save(tag);
            persistedTags.add(tag);
        }

        return persistedTags;
    }

    private void generateLikesAndComments(List<ApplicationUser> users, List<Post> posts) {
        if (commentRepository.count() > 0) {
            LOGGER.debug("Likes and comments already generated.");
            return;
        }

        List<ApplicationUser> freshUsers = userRepository.findAllWithLikedPosts();

        LOGGER.debug("Generating likes and comments...");

        String[] commentTexts = {
            "Amazing shot!", "Love the colors here.", "Where was this taken?",
            "Stunning!", "Great composition.", "Inspiring work.", "Beautiful!",
            "Looks so peaceful.", "Nice perspective.", "Well done.", "Wow, incredible!",
            "What camera did you use?",

            "Incredible lighting! 📸",
            "Such a mood.",
            "This is my new wallpaper.",
            "Can't stop looking at this.",

            "Hey @user1, you need to see this!",
            "Reminds me of our trip @user2",
            "@admin is this allowed? Just kidding, great pic!",

            "I need to visit ~Paris soon.",
            "Nothing beats the sunsets in ~London.",
            "Is this near ~Ludesch?",

            "Absolutely perfect #Nature",
            "Speechless... #Photography #Art",

            "Take me back to ~Bali @user5 #vacation",
            "Best #StreetPhotography I've seen today! ~Berlin"
        };

        for (Post post : posts) {
            int numLikes = random.nextInt(11);
            List<ApplicationUser> shuffledUsers = new ArrayList<>(freshUsers);
            Collections.shuffle(shuffledUsers, random);

            for (int i = 0; i < numLikes && i < shuffledUsers.size(); i++) {
                shuffledUsers.get(i).getLikedPosts().add(post);
            }

            int numComments = random.nextInt(5);
            for (int i = 0; i < numComments; i++) {
                ApplicationUser commenter = freshUsers.get(random.nextInt(freshUsers.size()));
                Comment comment = new Comment();
                comment.setContent(commentTexts[random.nextInt(commentTexts.length)]);
                comment.setCreatedAt(post.getCreatedAt().toLocalDateTime().plusHours(random.nextInt(48) + 1));
                comment.setAuthor(commenter);
                comment.setPost(post);
                commentRepository.save(comment);
            }
        }

        userRepository.saveAll(freshUsers);
        LOGGER.debug("Successfully generated likes and comments.");
    }
}