package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true, length = 255)
    private String username;

    @Column(nullable = false, length = 255)
    private String displayName;

    @Column(nullable = true)
    private String avatarUrl;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = true)
    private LocalDateTime dateOfBirth;

    @Column(nullable = false)
    private LocalDateTime memberSince;

    @Column(nullable = true, length = 1000)
    private String biography;

    @Column(nullable = false)
    private Boolean isAdmin;

    @Column(nullable = false)
    private Boolean isBanned;

    // A user follows many other users
    @ManyToMany
    @JoinTable(
        name = "user_follows",
        joinColumns = @JoinColumn(name = "follower_id"),
        inverseJoinColumns = @JoinColumn(name = "followed_id")
    )
    private List<User> following;

    // A user is followed many other users
    @ManyToMany(mappedBy = "following")
    private List<User> followers;

    // A user creates many collections
    @OneToMany(mappedBy = "creator")
    private List<Collection> collections;

    // A user authors many posts
    @OneToMany(mappedBy = "author")
    private List<Post> posts;

    // A user likes many posts
    @ManyToMany
    @JoinTable(
        name = "user_likes_post",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "post_id")
    )
    private List<Post> likedPosts;

    // A user authors many comments
    @OneToMany(mappedBy = "author")
    private List<Comment> comments;

    // A user authors receives many notifications
    @OneToMany(mappedBy = "recipient")
    private List<Notification> receivedNotifications;

    // A user authors triggers many notifications
    @OneToMany(mappedBy = "actor")
    private List<Notification> triggeredNotifications;

    // A user preference many tags
    @ManyToMany
    @JoinTable(
        name = "user_tag_preferences",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_name")
    )
    private List<Tag> preferences;

    // Constructors, Getters, and Setters...
}