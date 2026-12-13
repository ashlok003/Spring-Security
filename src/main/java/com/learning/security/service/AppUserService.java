package com.learning.security.service;
// Import the Service annotation.
// It tells Spring that this class contains service-layer logic
// and should be registered as a Spring-managed bean.
import org.springframework.stereotype.Service;

// Import our AppUser entity.
// We will use this class to represent user data.
import com.learning.security.entity.AppUser;

// Import our repository.
// The repository provides database operations for AppUser.
import com.learning.security.repository.AppUserRepository;


// List represents multiple AppUser objects.
import java.util.List;

// Optional represents a value that may or may not exist.
import java.util.Optional;
/*
 * @Service marks this class as a service-layer component.
 *
 * During component scanning, Spring discovers this class
 * and registers an instance of it as a Spring bean.
 * This class will contain business logic related to users.
 */
@Service
public class AppUserService {

    /*
     * DEPENDENCY DECLARATION
     * AppUserService depends on AppUserRepository
     * to communicate with the database.
     * private:
     * Only this class can directly access this field.
     * final:
     * The repository reference must be assigned once
     * through the constructor and cannot be reassigned.
     */
    private final AppUserRepository appUserRepository;

    /*
     * CONSTRUCTOR INJECTION
     * Spring automatically provides the AppUserRepository
     * bean when creating an AppUserService object.
     * Because this class has only one constructor,
     * @Autowired is not required.
     * Spring performs dependency injection automatically.
     */
    public AppUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    /*
     * SAVE USER METHOD
     * This method accepts an AppUser object and saves it
     * using the repository.
     * The service method is the place where we can later
     * add business rules such as checking duplicate
     * usernames or validating registration requirements.
     * @param appUser The user object that needs to be saved.
     * @return The saved AppUser object.
     */
    public AppUser saveUser(AppUser appUser) {

        // Delegate the actual database operation to the repository.
        // JpaRepository's save() method persists the entity.
        return appUserRepository.save(appUser);
    }

    /*
     * GET ALL USERS
     *
     * Retrieves every user record from the database.
     *
     * @return List of AppUser objects.
     */
    public List<AppUser> getAllUsers() {

        // findAll() retrieves all records from the app_users table.
        return appUserRepository.findAll();
    }

    /*
     * GET USER BY ID
     *
     * Retrieves a particular user using their primary key.
     *
     * @param userId The ID of the user we want to retrieve.
     *
     * @return Optional containing the AppUser if found.
     *         Otherwise, returns Optional.empty().
     */
    public Optional<AppUser> getUser(Long userId) {

        // findById() searches for a record using its primary key.
        // It returns Optional because the requested user may not exist.
        return appUserRepository.findById(userId);
    }

}
