package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @Column(length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    private TagType type;

    @ManyToMany(mappedBy = "preferences")
    private List<User> preferredBy;

    @OneToMany(mappedBy = "tag", cascade = CascadeType.ALL)
    private List<PostTag> postTags;

    // Constructors, Getters, and Setters...
}
