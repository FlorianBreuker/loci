package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long imageId;

    @Column(nullable = true)
    private String url;

    @Column(nullable = true)
    private double longitude;

    @Column(nullable = true)
    private double latitude;

    @Column(nullable = true)
    private int iso;

    @Column(nullable = true)
    private double shutterSpeed;

    @Column(nullable = true)
    private double aperture;

    @Column(nullable = true)
    private double focalLength;

    @Column(nullable = true, length = 255)
    private String camera;

    @Enumerated(EnumType.STRING)
    private LocationAccuracy locationAccuracy;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post; // "features" relationship

    // Constructors, Getters, and Setters...
}
