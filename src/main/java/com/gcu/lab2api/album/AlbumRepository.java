package com.gcu.lab2api.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface AlbumRepository extends JpaRepository<Album, Integer> {

    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}