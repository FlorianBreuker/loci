package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
