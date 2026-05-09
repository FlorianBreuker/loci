package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserPasswordChangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserProfileUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

public interface UserService extends UserDetailsService {

    /**
     * Find a user in the context of Spring Security based on the email address.
     * <br>
     * For more information have a look at this tutorial:
     * https://www.baeldung.com/spring-security-authentication-with-a-database
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exists
     */
    @Override
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

    /**
     * Find an application user based on the email address.
     *
     * @param email the email address
     * @return a application user
     */
    ApplicationUser findApplicationUserByEmail(String email);

    /**
     * Find an application user based on the username.
     *
     * @param username the username
     * @return a application user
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
     * @return the UserProfileDto, if successful
     */
    UserProfileDto create(UserCreateDto userCreateDto) throws ValidationException, ConflictException;

    /**
     * Change the password of an authenticated user.
     *
     * @param username              the authenticated username
     * @param userPasswordChangeDto current and new password
     * @throws ValidationException if validation fails
     * @throws ConflictException if update conflicts with current user state
     */
    void changePassword(String username, UserPasswordChangeDto userPasswordChangeDto) throws ValidationException, ConflictException;

    /**
     * Update display name and/or avatar of an authenticated user.
     *
     * @param username             the authenticated username
     * @param userProfileUpdateDto profile update data
     * @return updated user profile
     */
    UserProfileDto updateProfile(String username, UserProfileUpdateDto userProfileUpdateDto);
}
