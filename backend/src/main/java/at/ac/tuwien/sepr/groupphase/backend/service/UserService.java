package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NetworkUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserPasswordChangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.map.MapPostPinDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

public interface UserService extends UserDetailsService {

    /**
     * Find a user in the context of Spring Security based on the email address.
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exist
     */
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

    /**
     * Find an application user based on the email address.
     *
     * @param email the email address
     * @return the application user
     */
    ApplicationUser findApplicationUserByEmail(String email);

    /**
     * Find an application user based on the username.
     *
     * @param username the username
     * @return the application user
     */
    ApplicationUser findApplicationUserByUsername(String username);

    /**
     * Log in a user.
     *
     * @param userLoginDto login credentials
     * @return the JWT, if successful
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials are bad
     */
    String login(UserLoginDto userLoginDto);

    /**
     * Find all user entries ordered by their id (descending).
     *
     * @return ordered list of all user entries
     */
    List<UserProfileDto> findAll();

    /**
     * Create a user.
     *
     * @param userCreateDto user data
     * @return the created UserProfileDto
     * @throws ValidationException if input data is invalid
     * @throws ConflictException   if username or email is already taken
     */
    UserProfileDto create(UserCreateDto userCreateDto) throws ValidationException, ConflictException;

    /**
     * Get the public profile of a user by their username (US4 and US37).
     *
     * @param currentUsername the username of the currently authenticated user
     * @param targetUsername  the username to look up
     * @return the public UserProfileDetailDto containing counts, recent posts, and follow status
     * @throws NotFoundException if no user with that username exists
     */
    UserProfileDetailDto getUserProfile(String currentUsername, String targetUsername) throws NotFoundException;

    /**
     * Get the public preferences and locations of an authenticated user.
     *
     * @param username he authenticated username
     * @return the public UserProfileDetailDto containing counts and recent posts
     * @throws NotFoundException if no user with that username exists
     */
    PreferencesLocationDto getPreferencesLocations(String username) throws NotFoundException;

    /**
     * Change the password of an authenticated user.
     *
     * @param username              the authenticated username
     * @param userPasswordChangeDto current and new password
     * @throws ValidationException if validation fails
     * @throws ConflictException   if update conflicts with current user state
     */
    void changePassword(String username, UserPasswordChangeDto userPasswordChangeDto)
        throws ValidationException, ConflictException;

    /**
     * Update display name and/or avatar of an authenticated user.
     *
     * @param username             the authenticated username
     * @param userProfileUpdateDto profile update data
     * @return updated user profile
     */
    UserProfileDto updateProfile(String username, UserProfileUpdateDto userProfileUpdateDto) throws ValidationException;

    /**
     * Deletes a user by their username.
     *
     * @param username the authenticated username
     */
    void deleteProfile(String username);

    /**
     * Follow another user (US37).
     *
     * @param currentUsername the authenticated user who is following
     * @param targetUsername  the user to be followed
     * @throws NotFoundException if target user doesn't exist
     * @throws ConflictException if already following or trying to follow oneself
     */
    void followUser(String currentUsername, String targetUsername) throws NotFoundException, ConflictException;

    /**
     * Unfollow another user (US37).
     *
     * @param currentUsername the authenticated user who is unfollowing
     * @param targetUsername  the user to be unfollowed
     * @throws NotFoundException if target user doesn't exist
     * @throws ConflictException if not currently following
     */
    void unfollowUser(String currentUsername, String targetUsername) throws NotFoundException, ConflictException;

    /**
     * Retrieves all geotagged posts for a user's profile map (US40).
     * Posts with locationAccuracy NONE are excluded. MODERATE accuracy posts
     * are included with coordinates already fuzzed at upload time.
     *
     * @param username the username of the profile being viewed (case-insensitive)
     * @return list of map pin DTOs; empty list if the user has no qualifying posts
     * @throws NotFoundException if no user with the given username exists
     */
    List<MapPostPinDto> getProfileMapPins(String username);

    /**
     * Retrieves the list of users who follow the specified user (US38).
     * Returns an empty list if the user has no followers.
     *
     * @param username the username of the target user (case-insensitive)
     * @return ordered list of {@link NetworkUserDto} representing each follower
     * @throws NotFoundException if no user with the given username exists
     */
    List<NetworkUserDto> getFollowers(String username) throws NotFoundException;

    /**
     * Retrieves the list of users that the specified user follows (US38).
     * Returns an empty list if the user follows nobody.
     *
     * @param username the username of the target user (case-insensitive)
     * @return ordered list of {@link NetworkUserDto} representing each followed account
     * @throws NotFoundException if no user with the given username exists
     */
    List<NetworkUserDto> getFollowing(String username) throws NotFoundException;

    /**
     * Sets the Ban status of a User.
     *
     * @param username the username of the target user
     * @param banned true to ban the user and false to unban
     */
    void setBanOfUser(String username, boolean banned) throws ConflictException;
}