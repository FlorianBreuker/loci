package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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

    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author; // "crud" relationship

    @ManyToMany(mappedBy = "likedPosts")
    private List<User> likedBy;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<Comment> comments; // "has" relationship

    @ManyToMany(mappedBy = "posts")
    private List<Collection> collections; // "in" relationship

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<Image> images; // "features" relationship

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostTag> postTags; // Relationship to the association class

    // Constructors, Getters, and Setters...
}
