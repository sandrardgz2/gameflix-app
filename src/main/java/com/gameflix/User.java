package com.gameflix;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Model class.
 *
 * @Entity maps to a database table
 * @Table names the table "users"
 *
 * JPA/Hibernate will create a "users" table with columns matching these fields automatically.
 */
@Entity
@Table(name = "users")
public class User {

    // The primary key
    // @Column(name = ...) makes the database column "user_id"
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long user_id;

    // Must be present and unique.
    @Column(nullable = false, unique = true)
    private String username;

    // Store the BCrypt HASH here.
    @Column(nullable = false)
    private String password;

    // Stored as text ("USER"/"ADMIN"). Nullable so accounts created before this
    // column existed still load; getRole() treats null as USER.
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Role role = Role.USER;

    // JPA requires a no-argument constructor.
    public User() {
    }

    public User(String username, String password) {
        this(username, password, Role.USER);
    }

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters and setters let JPA read/write the fields.
    public Long getUserId() {
        return user_id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role == null ? Role.USER : role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
