package com.thesis.fridge.auth.entities;

import com.thesis.fridge.auth.entities.Role;
import com.thesis.fridge.userProfile.ColorMode;
import com.thesis.fridge.userProfile.ColorTheme;
import com.thesis.fridge.userProfile.Language;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Data
@Table(name = "users")
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(name = "display_name")
    private String username;
    private String email;

    @Column(name = "password_hash")
    private String password;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @CreationTimestamp
    private Instant createdAt;

    @Column(name="profile_picture")
    private String profilePictureName;

    @Enumerated(EnumType.STRING)
    @Column(name = "language")
    private Language language;

    @Enumerated(EnumType.STRING)
    @Column(name = "color_theme", nullable = false)
    private ColorTheme colorTheme = ColorTheme.GREEN;

    @Enumerated(EnumType.STRING)
    @Column(name = "color_mode", nullable = false)
    private ColorMode colorMode = ColorMode.SYSTEM;

    public User(String username, String email, String password, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
