package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationUserRepository extends JpaRepository<ApplicationUser, Long> {
    /**
     * Finds a user by their email address.
     * * @param email the email to search for
     *
     * @return an Optional containing the User if found, or empty if not.
     */
    Optional<ApplicationUser> findByEmailIgnoreCase(String email);

    /**
     * Checks if the email is already taken.
     * * @param email the email to search for
     *
     * @return true if it is taken, else false
     */
    boolean existsApplicationUsersByEmail(String email);

    /**
     * Checks if a username is already taken.
     * * @param username the username to search for
     *
     * @return true if it is taken, else false
     */
    boolean existsApplicationUsersByUsername(String username);

    /**
     * Finds a user by their username.
     * * @param username the username to search for
     *
     * @return an Optional containing the User if found, or empty if not.
     */
    Optional<ApplicationUser> findByUsernameIgnoreCase(String username);

    /**
     * Find all user entries ordered by id (descending).
     *
     * @return ordered list of all user entries
     */
    List<ApplicationUser> findAllByOrderByIdDesc();

    @Query("""
            SELECT DISTINCT u
            FROM ApplicationUser u
            LEFT JOIN FETCH u.following
            """)
    List<ApplicationUser> findAllWithFollowing();
}
