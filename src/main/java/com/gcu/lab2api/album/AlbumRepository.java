package com.gcu.lab2api.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface AlbumRepository extends JpaRepository<Album, Integer> {

    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query(
            value = """
                    select new com.gcu.lab2api.album.AlbumSummary(
                        a.albumId, a.title, ar.name)
                    from Album a
                    join Artist ar on ar.artistId = a.artistId
                    """,
            countQuery = """
                    select count(a)
                    from Album a
                    join Artist ar on ar.artistId = a.artistId
                    """)
    Page<AlbumSummary> findAlbumSummaries(Pageable pageable);
}