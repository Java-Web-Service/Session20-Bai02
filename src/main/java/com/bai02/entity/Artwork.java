package com.bai02.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "artworks")
@Data
public class Artwork {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private boolean isPublished;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private Account owner;
}