package com.gcu.lab2api.album;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;

    public AlbumService(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

        public Page<AlbumDto> getAllAlbums(String title, Pageable pageable) {
        if (title == null || title.isBlank()) {
            return albumRepository.findAll(pageable).map(this::toDto);
        }

        return albumRepository.findByTitleContainingIgnoreCase(title.strip(), pageable)
            .map(this::toDto);
    }

    public Page<AlbumSummary> getAlbumSummaries(String artistName, Pageable pageable) {
        String filter = artistName == null ? "" : artistName.strip();
        return albumRepository.findAlbumSummaries(filter, pageable);
    }

    public Optional<AlbumDto> getAlbumById(Integer id) {
        return albumRepository.findById(id)
            .map(this::toDto);
    }

    public AlbumDto createAlbum(AlbumDto dto) {
        Album album = new Album();
        album.setAlbumId(dto.albumId());
        album.setTitle(dto.title());
        album.setArtistId(dto.artistId());

        return toDto(albumRepository.save(album));
    }

    public Optional<AlbumDto> updateAlbum(Integer id, AlbumDto dto) {
        return albumRepository.findById(id)
                .map(existingAlbum -> {
                    existingAlbum.setTitle(dto.title());
                    existingAlbum.setArtistId(dto.artistId());

                    return toDto(albumRepository.save(existingAlbum));
                });
    }

    public boolean deleteAlbum(Integer id) {
        if (!albumRepository.existsById(id)) {
            return false;
        }

        albumRepository.deleteById(id);
        return true;
    }

    private AlbumDto toDto(Album album) {
        return new AlbumDto(
                album.getAlbumId(),
                album.getTitle(),
                album.getArtistId()
        );
    }
}