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
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class AlbumControllerIntegrationTests {

    private static final Integer TEST_ALBUM_ID = 9999;

    @Test
    @Transactional
    @Sql("/album-summary-test.sql")
    @WithMockUser(authorities = "ROLE_USER")
    void albumCollectionReturnsOneAlbumPerPageAndCountsBothMatches() throws Exception {
        mockMvc.perform(get("/api/albums")
                        .param("title", "Fixture Album")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "albumId"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].albumId").value(-602))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @Transactional
    @Sql("/album-summary-test.sql")
    @WithMockUser(authorities = "ROLE_USER")
    void userCanPageAlbumSummariesWithArtistNameAndTrackCount() throws Exception {
        for (int page = 0; page < 2; page++) {
            mockMvc.perform(get("/api/albums/summaries")
                            .param("artistName", "sIx FiXtUrE")
                            .param("sort", "albumId")
                            .param("size", "1")
                            .param("page", String.valueOf(page)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(page))
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.totalElements").value(2))
                    .andExpect(jsonPath("$.content[0].artistName").value("Lab Six Fixture Artist"))
                    .andExpect(jsonPath("$.content[0].title").value(
                            page == 0 ? "Fixture Album A" : "Fixture Album B"))
                    .andExpect(jsonPath("$.content[0].trackCount").value(page == 0 ? 2 : 0));
        }
    }

    @Test
    @WithMockUser(authorities = "ROLE_USER")
    void titleSearchWithNoMatchesReturnsEmptyPage() throws Exception {
        mockMvc.perform(get("/api/albums")
                        .param("title", "zzzz-lab6-no-match"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @WithAnonymousUser
    void anonymousUserCannotReadAlbumSummaries() throws Exception {
        mockMvc.perform(get("/api/albums/summaries")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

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