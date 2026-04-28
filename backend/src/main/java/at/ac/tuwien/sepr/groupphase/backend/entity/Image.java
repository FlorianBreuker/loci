package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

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

    // An image belongs to one post
    @OneToOne
    @JoinColumn(name = "post_id")
    private Post post;

    // Constructors, Getters, and Setters...
}
