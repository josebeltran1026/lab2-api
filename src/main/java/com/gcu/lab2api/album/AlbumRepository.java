package com.gcu.lab2api.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface AlbumRepository extends JpaRepository<Album, Integer> {

    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query(
                value = """
                    select new com.gcu.lab2api.album.AlbumSummary(
                        a.albumId, a.title, ar.name, count(t.trackId))
                    from Album a
                    join Artist ar on ar.artistId = a.artistId
                    left join Track t on t.albumId = a.albumId
                    where :artistName = ''
                       or locate(lower(:artistName), lower(ar.name)) > 0
                    group by a.albumId, a.title, ar.name
                    """,
            countQuery = """
                    select count(a)
                    from Album a
                    join Artist ar on ar.artistId = a.artistId
                    where :artistName = ''
                       or locate(lower(:artistName), lower(ar.name)) > 0
                    """)
    Page<AlbumSummary> findAlbumSummaries(
            @Param("artistName") String artistName, Pageable pageable);
}
