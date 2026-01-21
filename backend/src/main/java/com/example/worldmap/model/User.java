package com.example.worldmap.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "home_country", length = 2)
    private String homeCountry;

    @Column(name = "theme_color", length = 7)
    private String themeColor;

    @Column(name = "created_at", updatable = false, insertable = false)
    private Instant createdAt;
}