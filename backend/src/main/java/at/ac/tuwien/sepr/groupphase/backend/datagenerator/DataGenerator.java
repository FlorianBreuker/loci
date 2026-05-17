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

        // 3. Generate Posts, Images, and PostTags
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
                .limit(10)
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

        for (int i = 0; i < POST_COUNT; i++) {
            Post post = new Post();

            post.setContent(contents[random.nextInt(contents.length)]);
            post.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(14)));

            ApplicationUser author = existingUsers.get(random.nextInt(existingUsers.size()));
            post.setAuthor(author);

            Image image = generateImage(post, i);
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
