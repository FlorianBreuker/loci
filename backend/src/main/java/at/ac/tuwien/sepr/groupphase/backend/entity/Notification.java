package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(nullable = false)
    private Boolean read;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    // A notification is addressed to one user
    @ManyToOne
    @JoinColumn(name = "recipient_id")
    private User recipient;

    // A notification is triggered by one user
    @ManyToOne
    @JoinColumn(name = "actor_id")
    private User actor;

    // Constructors, Getters, and Setters...
}
