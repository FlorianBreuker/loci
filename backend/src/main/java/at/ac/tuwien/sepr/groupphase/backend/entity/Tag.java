package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @Column(length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    private TagType type;

    // A tag is preferred by many users
    @ManyToMany(mappedBy = "preferences")
    private List<User> preferredBy;

    // A tag is in relation to many posts
    @OneToMany(mappedBy = "tag", cascade = CascadeType.ALL)
    private List<PostTag> postTags;

    // Constructors, Getters, and Setters...
}
