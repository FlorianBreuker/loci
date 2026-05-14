package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PostMapPinDto;

import java.util.List;

/**
 * A services dedicated for the map implementation in the frontend.
 */
public interface MapService {
    /**
     * Returns all posts created by friends of the user.
     *
     * @param username the user whose friends posts will be shown
     * @return posts of the friends
     */
    List<PostMapPinDto> getFriendsPosts(String username);
}
