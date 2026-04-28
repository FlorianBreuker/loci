package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long postId;

    @Column(nullable = true, length = 500)
    private String content;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = true, length = 500)
    private String advertiser;

    @Transient
    private int likes;

    // A post is created by one user
    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;

    // A post can be liked by many users
    @ManyToMany(mappedBy = "likedPosts")
    private List<User> likedBy;

    // A post can have many comments
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<Comment> comments;

    // A post can belong to many collections
    @ManyToMany(mappedBy = "posts")
    private List<Collection> collections;

    // A post contains exactly one image
    @OneToOne(mappedBy = "post", cascade = CascadeType.ALL)
    private Image images;

    // A post has many tags
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostTag> postTags;

    // Constructors, Getters, and Setters...
}
