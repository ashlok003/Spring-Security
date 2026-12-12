package com.learning.security.controller;

// Imports the annotation used to create REST API controllers.
import org.springframework.web.bind.annotation.RestController;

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
}
