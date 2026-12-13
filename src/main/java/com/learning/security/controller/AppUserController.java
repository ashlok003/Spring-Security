package com.learning.security.controller;

// Imports the annotation used to create REST API controllers.
import org.springframework.web.bind.annotation.*;

// Defines a common URL prefix for all endpoints in this controller.
import org.springframework.web.bind.annotation.RequestMapping;

// Handles HTTP POST requests.
import org.springframework.web.bind.annotation.PostMapping;

// Converts incoming JSON request data into a Java object.
import org.springframework.web.bind.annotation.RequestBody;

// Imports our AppUser entity.
import com.learning.security.entity.AppUser;

// Imports our service layer.
// The controller delegates business operations to this service.
import com.learning.security.service.AppUserService;

// Optional represents a user that may or may not exist.
import java.util.Optional;

// List represents multiple AppUser objects.
import java.util.List;

// ResponseEntity allows us to control the HTTP response
// and return appropriate status codes.
import org.springframework.http.ResponseEntity;

// Handles HTTP GET requests containing a path variable.


/*
 * @RestController combines:
 * 1. @Controller: Registers this class as a Spring MVC controller.
 * 2. @ResponseBody: Writes returned objects directly into
 *    the HTTP response body, usually as JSON.
 * This class handles incoming user-related HTTP requests.
 */
@RestController


/*
 * Defines the common URL prefix for this controller.
 * All endpoint mappings inside this class will start with:
 * /api/users
 */
@RequestMapping("/api/users")
public class AppUserController {

    /*
     * Dependency on AppUserService.
     * The controller does not directly communicate with MySQL.
     * It delegates user operations to the service layer.
     * final prevents reassignment of this reference.
     */
    private final AppUserService appUserService;

    /*
     * Constructor injection.
     * Spring automatically provides the AppUserService bean
     * when creating this controller.
     */
    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    /*
     * Handles HTTP POST requests at:
     * POST /api/users
     * @RequestBody tells Spring to convert the incoming JSON
     * request body into an AppUser Java object.
     * The service saves the user through the repository.
     * Spring converts the returned AppUser object into JSON
     * and sends it as the HTTP response.
     */
    @PostMapping
    public AppUser createUser(@RequestBody AppUser appUser) {

        // Delegate the save operation to the service layer.
        return appUserService.saveUser(appUser);
    }

    /*
     * GET ALL USERS
     *
     * HTTP Method: GET
     * Endpoint: /api/users
     * Example: GET /api/users
     * @return HTTP response containing the list of all users.
     */
    @GetMapping
    public List<AppUser> getAllUsers() {

        // Delegate the find-all operation to the service layer.
        return appUserService.getAllUsers();
    }


    /*
     * GET USER BY ID
     * HTTP Method: GET
     * Endpoint: /api/users/{id}
     * Example: GET /api/users/1
     * @PathVariable extracts the ID from the URL.
     * ResponseEntity allows us to return:
     * 200 OK when the user exists.
     * 404 NOT FOUND when the user doesn't exist.
     * @param id Primary key of the requested user.
     * @return HTTP response containing the user or 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AppUser> getUserById(
            @PathVariable Long id) {

        // Ask the service to find the user by primary key.
        Optional<AppUser> user = appUserService.getUser(id);

        // If a user exists, return HTTP 200 with the user JSON.
        // Otherwise, return HTTP 404 without a response body.
        return user
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
