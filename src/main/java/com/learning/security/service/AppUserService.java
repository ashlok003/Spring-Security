
package com.learning.security.service;

// Spring annotations and security dependencies.
// Import the Service annotation.
// It tells Spring that this class contains service-layer logic
// and should be registered as a Spring-managed bean.

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Application entity and repository.
// Import our AppUser entity.
// We will use this class to represent user data.
import com.learning.security.entity.AppUser;

// Import our repository.
// The repository provides database operations for AppUser.
import com.learning.security.repository.AppUserRepository;

// Java utility classes.

// List represents multiple AppUser objects.
import java.util.List;

// Optional represents a value that may or may not exist.
import java.util.Optional;
/*
 * @Service marks this class as a service-layer component.
 * Spring discovers this class during component scanning
 * and registers an instance as a Spring-managed bean. *
 * During component scanning, Spring discovers this class
 * and registers an instance of it as a Spring bean.
 * This class will contain business logic related to users.
 */
@Service
public class AppUserService {

    /*
     * DEPENDENCY DECLARATIONS
     * AppUserRepository handles database operations.
     * PasswordEncoder handles secure password hashing.
     * final ensures both dependencies are initialized
     * through the constructor and cannot be reassigned.
     */
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    /*
     * CONSTRUCTOR INJECTION
     * Spring performs dependency injection automatically.
     * Spring automatically provides both required beans.
     * Because this class has only one constructor,
     * @Autowired is not required.
     */
    public AppUserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        // Inject the repository responsible for database operations.
        this.appUserRepository = appUserRepository;

        // Inject the PasswordEncoder configured in SecurityConfig.
        this.passwordEncoder = passwordEncoder;
    }

    /*
     * SAVE USER METHOD
     * Accepts an AppUser object and saves it using the repository.
     * We will add password encoding to this method in our next step.
     * @param appUser The user object that needs to be saved.
     * @return The saved AppUser object.
     */
    public AppUser saveUser(AppUser appUser) {

        // Delegate the database operation to JpaRepository.
        return appUserRepository.save(appUser);
    }

    /*
     * GET ALL USERS
     *
     * Retrieves all user records from the database.
     *
     * @return List of AppUser objects.
     */
    public List<AppUser> getAllUsers() {

        // Retrieve all records from the app_users table.
        return appUserRepository.findAll();
    }

    /*
     * GET USER BY ID
     * @param userId Primary key of the requested user.
     * @return Optional containing the user if found;
     *         otherwise, Optional.empty().
     */
    public Optional<AppUser> getUser(Long userId) {

        // Search for a user using its primary key.
        return appUserRepository.findById(userId);
    }

}
