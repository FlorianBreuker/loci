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

// Created with AI-Support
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

        List<Tag> tags = tagRepository.count() == 0 ? generateTags() : tagRepository.findAll();
        List<ApplicationUser> users = userRepository.count() == 0 ? generateUsers(tags) : userRepository.findAllWithFollowing();

        ensureFeedUserPresentation(users);
        ensureFeedRelations(users);
        generatePostsImagesAndTags(users, tags);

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
            user.setMemberSince(LocalDateTime.now());
            for (ApplicationUser persistedUser : persistedUsers) {
                user.addFollowing(persistedUser);
            }

            Collections.shuffle(existingTags, random);
            List<Tag> randomTags = existingTags.stream()
                .limit(10)
                .toList();
            user.setPreferences(randomTags);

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

        boolean changed = false;
        for (int i = 0; i < users.size(); i++) {
            ApplicationUser current = users.get(i);
            ApplicationUser target = users.get((i + 1) % users.size());
            boolean alreadyFollowing = current.getFollowing().stream()
                .anyMatch(f -> f.getUsername().equalsIgnoreCase(target.getUsername()));

            if (!alreadyFollowing && !current.getUsername().equalsIgnoreCase(target.getUsername())) {
                current.getFollowing().add(target);
                changed = true;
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

    public List<Post> generatePostsImagesAndTags(List<ApplicationUser> existingUsers, List<Tag> existingTags) {
        List<Post> persistedPosts = new ArrayList<>();

        long existingCount = postRepository.count();
        if (existingCount >= POST_COUNT) {
            LOGGER.debug("Posts already generated");
            return persistedPosts;
        }

        int toGenerate = (int) (POST_COUNT - existingCount);
        int recentSeedCount = Math.min(6, toGenerate);
        for (int i = 0; i < toGenerate; i++) {
            Post post = new Post();

            post.setContent(contents[random.nextInt(contents.length)]);
            post.setCreatedAt(generateCreatedAt(i, recentSeedCount));

            ApplicationUser author = existingUsers.get(random.nextInt(existingUsers.size()));
            post.setAuthor(author);

            Image image = generateImage(post, (int) existingCount + i);
            post.setImage(image);

            List<PostTag> postTags = new ArrayList<>();
            int numberOfTags = random.nextInt(10) + 1;

            List<Tag> shuffledTags = new ArrayList<>(existingTags);
            Collections.shuffle(shuffledTags);

            for (int j = 0; j < numberOfTags && j < shuffledTags.size(); j++) {
                PostTag postTag = new PostTag();
                postTag.setPost(post);
                postTag.setTag(shuffledTags.get(j));
                postTags.add(postTag);
            }
            post.setPostTags(postTags);

            postRepository.save(post);
            persistedPosts.add(post);
        }
        return persistedPosts;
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

}
