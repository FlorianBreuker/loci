package at.ac.tuwien.sepr.groupphase.backend.basetest;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public interface TestData {

    Long ID = 1L;
    String TEST_NEWS_TITLE = "Title";
    String TEST_NEWS_SUMMARY = "Summary";
    String TEST_NEWS_TEXT = "TestMessageText";
    LocalDateTime TEST_NEWS_PUBLISHED_AT =
        LocalDateTime.of(2019, 11, 13, 12, 15, 0, 0);

    String BASE_URI = "/api/v1";
    String MESSAGE_BASE_URI = BASE_URI + "/messages";
    String POST_BASE_URI = BASE_URI + "/posts";
    String MAP_BASE_URI = BASE_URI + "/maps";
    String COMMENT_BASE_URI = BASE_URI + "/comments";
    String USERS_BASE_URI = BASE_URI + "/users";
    String AUTH_BASE_URI = BASE_URI + "/authentication";
    String PROFILE_BASE_URI = USERS_BASE_URI + "/profile";

    String ADMIN_USER_EMAIL = "admin@email.com";
    String ADMIN_USER_USERNAME = "admin";
    List<String> ADMIN_ROLES = new ArrayList<>() {
        {
            add("ROLE_ADMIN");
            add("ROLE_USER");
        }
    };

    String[] TEST_LOCATIONS = {"test-location-1",
        "test-location-2"};

    String[] TEST_PREFERENCES = {"test-preference-1",
        "test-preference-2"};

    String DEFAULT_USER_EMAIL = "default@email.com";
    String DEFAULT_USER_USERNAME = "default";
    List<String> USER_ROLES = new ArrayList<>() {
        {
            add("ROLE_USER");
        }
    };

    String TEST_POST_CONTENT = "This is a beautiful test post! ~zuhause #fortnite";
    String TEST_POST_ADVERTISER = "Test Advertiser Inc.";

    String TEST_COMMENT_CONTENT = "This is a beautiful test comment!";
    String TEST_TOP_COMMENT_CONTENT = "This is a top level comment!";
    String TEST_REPLY_COMMENT_CONTENT = "This is a reply comment!";
    String TEST_NESTED_REPLY_COMMENT = "Nested reply";

    // EXIF & Location Constants
    Double TEST_LATITUDE = 48.2082;
    Double TEST_LONGITUDE = 16.3738;
    Integer TEST_ISO = 400;
    Double TEST_SHUTTER_SPEED = 0.002;
    Double TEST_APERTURE = 5.6;
    Double TEST_FOCAL_LENGTH = 35.0;
    String TEST_CAMERA = "Canon EOS R5";
    LocationAccuracy TEST_LOCATION_ACCURACY = LocationAccuracy.PRECISE;
}
