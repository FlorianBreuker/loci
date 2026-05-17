package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapQueryDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.List;

/**
 * A services dedicated for the map implementation in the frontend.
 */
public interface MapService {
    /**
     * Returns posts created by friends of the user based on the query.
     *
     * @param username the user whose posts will be shown
     * @param query    the query which filters the requested posts
     * @return posts of the friends
     */
    List<MapPostPinDto> getFriendsPosts(String username, MapQueryDto query) throws ValidationException;

    /**
     * Returns posts the algorithm chose for the user based on the query.
     *
     * @param username the user whose posts will be shown
     * @param query    the query which filters the requested posts
     * @return posts selected by the algorithm
     */
    List<MapPostPinDto> getForYouPosts(String username, MapQueryDto query) throws ValidationException;

    /**
     * Returns current trending posts for the user based on the query.
     *
     * @param username the user whose posts will be shown
     * @param query    the query which filters the requested posts
     * @return trending posts
     */
    List<MapPostPinDto> getDiscoverPosts(String username, MapQueryDto query) throws ValidationException;
}
