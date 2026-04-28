package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long commentId;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    // A comment has one author
    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;

    // A comment belongs to one post
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    // A comment can be a reply to another comment.
    @ManyToOne
    @JoinColumn(name = "parent_id")
    private Comment parent;

    // A comment can have many replies
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<Comment> replies;

    // Constructors, Getters, and Setters...
}
