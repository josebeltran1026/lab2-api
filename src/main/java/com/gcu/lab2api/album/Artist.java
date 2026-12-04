package com.gcu.lab2api.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "artist")
class Artist {

    @Id
    @Column(name = "artist_id")
    private Integer artistId;

    @Column(name = "name", length = 120)
    private String name;

    protected Artist() {
    }
}