package com.gcu.lab2api.album;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class AlbumControllerIntegrationTests {

    private static final Integer TEST_ALBUM_ID = 9999;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlbumRepository albumRepository;

    @BeforeEach
    void setUp() {
        albumRepository.deleteById(TEST_ALBUM_ID);
    }

    @AfterEach
    void cleanUp() {
        albumRepository.deleteById(TEST_ALBUM_ID);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllAlbumsReturnsDefaultPage() throws Exception {
        int albumCount = Math.toIntExact(albumRepository.count());

        mockMvc.perform(get("/api/albums"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(Math.min(albumCount, 20)))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(albumCount));
    }

    @Test
    @WithMockUser(roles = "USER")
    void filtersAlbumsByPartialTitleIgnoringCase() throws Exception {
        Album album = new Album();
        album.setAlbumId(TEST_ALBUM_ID);
        album.setTitle("Live at LabSixTestHall");
        album.setArtistId(1);
        albumRepository.saveAndFlush(album);

        mockMvc.perform(get("/api/albums")
                        .param("title", "sIxTeSt")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].albumId").value(TEST_ALBUM_ID))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void createAlbumReturnsCreatedAlbum() throws Exception {
        String requestBody = """
                {
                    "albumId": 9999,
                    "title": "Integration Test Album",
                    "artistId": 1
                }
                """;

            mockMvc.perform(post("/api/albums")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.albumId").value(TEST_ALBUM_ID))
                .andExpect(jsonPath("$.title").value("Integration Test Album"))
                .andExpect(jsonPath("$.artistId").value(1));
    }

    @Test
    void updateAlbumReturnsUpdatedAlbum() throws Exception {
        Album album = new Album();
        album.setAlbumId(TEST_ALBUM_ID);
        album.setTitle("Original Test Album");
        album.setArtistId(1);
        albumRepository.save(album);

        String requestBody = """
                {
                    "albumId": 9999,
                    "title": "Updated Test Album",
                    "artistId": 1
                }
                """;

            mockMvc.perform(put("/api/albums/{id}", TEST_ALBUM_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.albumId").value(TEST_ALBUM_ID))
                .andExpect(jsonPath("$.title").value("Updated Test Album"));
    }

    @Test
    void deleteAlbumReturnsNoContent() throws Exception {
        Album album = new Album();
        album.setAlbumId(TEST_ALBUM_ID);
        album.setTitle("Album To Delete");
        album.setArtistId(1);
        albumRepository.save(album);

        mockMvc.perform(delete("/api/albums/{id}", TEST_ALBUM_ID).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotCreateUpdateOrDeleteAlbums() throws Exception {
        mockMvc.perform(post("/api/albums").with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/albums/{id}", TEST_ALBUM_ID).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/albums/{id}", TEST_ALBUM_ID).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAlbumByIdReturnsAlbum() throws Exception {
        Album album = new Album();
        album.setAlbumId(TEST_ALBUM_ID);
        album.setTitle("Album for GET by ID");
        album.setArtistId(1);
        albumRepository.saveAndFlush(album);

        mockMvc.perform(get("/api/albums/{id}", TEST_ALBUM_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.albumId").value(TEST_ALBUM_ID));
    }
}