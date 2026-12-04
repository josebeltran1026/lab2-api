package com.gcu.lab2api.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "track")
class Track {

    @Id
    @Column(name = "track_id")
    private Integer trackId;

    @Column(name = "album_id")
    private Integer albumId;

    protected Track() {
    }
}