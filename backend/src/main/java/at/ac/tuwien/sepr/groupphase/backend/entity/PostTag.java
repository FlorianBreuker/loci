package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Association table to add "generated" to a relation between a post and a tag.
// That helps the algorithm to focus more on the non-generated user selected tags
@Entity
@Table(name = "post_tags")
public class PostTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Boolean generated;

    // The relation belongs to one post
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    // The relation belongs to one tag
    @ManyToOne
    @JoinColumn(name = "tag_name")
    private Tag tag;

    // Constructors, Getters, and Setters...
}
