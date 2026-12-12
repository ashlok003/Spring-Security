package com.learning.security.repository;

// JpaRepository is provided by Spring Data JPA.
// It contains ready-made database operations.
import org.springframework.data.jpa.repository.JpaRepository;

// Import our entity class.
// This repository will manage AppUser objects.
import com.learning.security.entity.AppUser;

/*
 * AppUserRepository is our database access interface
 * for the AppUser entity.
 * We use an interface because Spring Data JPA
 * automatically generates its implementation.
 */
public interface AppUserRepository
        extends JpaRepository<AppUser, Long> {

    /*
     * We intentionally leave this interface empty.
     * JpaRepository already provides methods such as:
     * save()       - Insert or update an entity.
     * findById()   - Find an entity using its primary key.
     * findAll()    - Retrieve all entities.
     * deleteById() - Delete an entity using its primary key.
     * count()      - Count the number of records.
     * We will use these methods in upcoming lessons.
     */
}
