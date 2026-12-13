
package com.learning.security.entity;

// Imports all JPA annotations, such as @Entity, @Table,
// @Id, @GeneratedValue, and @Column.
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/*
 * AppUser represents a user in our application.
 *
 * @Entity tells JPA/Hibernate that this Java class
 * should be mapped to a database table.
 *
 * Hibernate uses this class to understand the structure
 * of the corresponding database table.
 */
@Entity

/*
 * @Table specifies the database table configuration.
 *
 * name = "app_users" means Hibernate maps this class
 * to a MySQL table named app_users.
 *
 * Without @Table, JPA normally uses the entity class
 * name as the default table name.
 */
@Table(name = "app_users")
public class AppUser {

    /*
     * PRIMARY KEY
     * @Id marks this field as the primary key of the table.
     * A primary key uniquely identifies every database record.
     */
    @Id

    /*
     * @GeneratedValue defines how the primary key is generated.
     * GenerationType.IDENTITY uses the database's identity
     * generation mechanism.
     * In MySQL, this typically maps to AUTO_INCREMENT.
     * We do not need to manually assign an ID when inserting
     * a new user.
     */
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * USERNAME COLUMN
     * @Column configures how this Java field maps
     * to a database column.
     * nullable = false:
     * The database column cannot contain NULL.
     * unique = true:
     * The database must not allow duplicate usernames.
     * length = 50:
     * Defines the maximum column length as 50 characters.
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /*
     * EMAIL COLUMN
     *
     * nullable = false:
     * Every user record must have an email.
     *
     * unique = true:
     * Two user records cannot have the same email.
     *
     * length = 100:
     * Sets the maximum column length to 100 characters.
     */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /*
     * DEFAULT CONSTRUCTOR
     * JPA requires an entity to have a no-argument constructor
     * with at least protected visibility.
     * Hibernate uses this constructor when it creates
     * Java objects from database records.
     * We are explicitly defining it here.
     */
    public AppUser() {
    }

    /*
     * GETTER FOR ID
     * Returns the user's ID.
     * Example:
     * Long userId = appUser.getId();
     */
    public Long getId() {
        return id;
    }

    /*
     * SETTER FOR ID
     * Assigns a value to the ID field.
     * In normal application usage, the database generates
     * the ID because we use GenerationType.IDENTITY.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /*
     * GETTER FOR USERNAME
     * Returns the username stored in this object.
     */
    public String getUsername() {
        return username;
    }

    /*
     * SETTER FOR USERNAME
     * Assigns a username to this object.
     * Example:
     * appUser.setUsername("ashlok");
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /*
     * GETTER FOR EMAIL
     * Returns the email stored in this object.
     */
    public String getEmail() {
        return email;
    }

    /*
     * SETTER FOR EMAIL
     * Assigns an email address to this object.
     * Example:
     * appUser.setEmail("user@example.com");
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /*
     * Stores the encoded password hash.
     * @JsonIgnore prevents Jackson from exposing the password
     * in JSON responses.
     * @Column maps this field to the database column.
     * @Getter and @Setter are Lombok annotations that generate
     * the getter and setter methods during compilation.
     */
    @JsonIgnore
    @Column(nullable = true)
    @Getter
    @Setter
    private String password;
}
