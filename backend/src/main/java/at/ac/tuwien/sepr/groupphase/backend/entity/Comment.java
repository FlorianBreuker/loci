package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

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

    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author; // "crud" relationship

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post; // "has" relationship

    // Constructors, Getters, and Setters...
}
