package com.gcu.lab2api.album;

public record AlbumSummary(
        Integer albumId,
        String title,
        String artistName,
        Long trackCount) {
}