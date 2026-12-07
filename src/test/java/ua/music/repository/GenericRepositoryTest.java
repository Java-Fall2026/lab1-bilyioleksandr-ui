package ua.music.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.music.model.Album;
import ua.music.model.Artist;
import ua.music.model.MusicGenre;
import ua.music.model.MusicUser;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericRepositoryTest {

    private GenericRepository<Artist> artistRepository;
    private Artist beatles;
    private Artist daftPunk;

    @BeforeEach
    void setUp() {
        artistRepository = new GenericRepository<>(Artist.class, Artist::artistCode);
        beatles = new Artist("ART-001", "The Beatles", "UK", 1960);
        daftPunk = new Artist("ART-005", "Daft Punk", "France", 1993);
    }

    @Test
    @DisplayName("Should find added entity by identity")
    void addAndFindByIdentity_returnsAddedItem() {
        artistRepository.add(beatles);

        Optional<Artist> found = artistRepository.findByIdentity("ART-001");

        assertTrue(found.isPresent());
        assertEquals(beatles, found.get());
        assertEquals(1, artistRepository.size());
    }

    @Test
    @DisplayName("Should return empty Optional when identity is not found")
    void findByIdentity_missingIdentity_returnsEmptyOptional() {
        artistRepository.add(beatles);

        Optional<Artist> found = artistRepository.findByIdentity("ART-999");

        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("Should throw DuplicateIdentityException on duplicate add")
    void add_duplicateIdentity_throwsDuplicateIdentityException() {
        artistRepository.add(beatles);
        Artist duplicate = new Artist("ART-001", "The Beatles Copy", "UK", 1960);

        DuplicateIdentityException ex = assertThrows(
                DuplicateIdentityException.class,
                () -> artistRepository.add(duplicate)
        );

        assertTrue(ex.getMessage().contains("ART-001"));
        assertTrue(ex.getMessage().contains("Artist"));
        assertEquals(1, artistRepository.size());
    }

    @Test
    @DisplayName("Should return false and keep size unchanged when addIfAbsent sees duplicate")
    void addIfAbsent_duplicateIdentity_returnsFalseWithoutChangingSize() {
        artistRepository.add(beatles);
        Artist duplicate = new Artist("ART-001", "The Beatles Copy", "UK", 1960);

        boolean inserted = artistRepository.addIfAbsent(duplicate);

        assertFalse(inserted);
        assertEquals(1, artistRepository.size());
    }

    @Test
    @DisplayName("Should remove existing entity and return false for missing identity")
    void removeByIdentity_existingAndMissing_behavesAsExpected() {
        artistRepository.add(beatles);
        artistRepository.add(daftPunk);

        assertTrue(artistRepository.removeByIdentity("ART-001"));
        assertFalse(artistRepository.removeByIdentity("ART-999"));
        assertEquals(1, artistRepository.size());
        assertTrue(artistRepository.findByIdentity("ART-001").isEmpty());
    }

    @Test
    @DisplayName("Should prevent external mutation of list returned by findAll")
    void findAll_returnedListIsUnmodifiable() {
        artistRepository.add(beatles);
        List<Artist> snapshot = artistRepository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(daftPunk));
        assertEquals(1, artistRepository.size());
    }

    @Test
    @DisplayName("Should work across multiple distinct entity types")
    void repository_worksWithDifferentEntityTypes() {
        artistRepository.add(beatles);

        GenericRepository<Album> albumRepository = new GenericRepository<>(Album.class, Album::upcCode);
        Album album = new Album("UPC-001", "Abbey Road", beatles, MusicGenre.ROCK, LocalDate.of(1969, 9, 26));
        albumRepository.add(album);

        assertEquals(1, artistRepository.size());
        assertEquals(1, albumRepository.size());
        assertEquals(album, albumRepository.findByIdentity("UPC-001").orElseThrow());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for null item or blank identity")
    void add_nullItemOrBlankIdentity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> artistRepository.add(null));

        GenericRepository<String> blankIdRepo = new GenericRepository<>(String.class, s -> s);
        assertThrows(IllegalArgumentException.class, () -> blankIdRepo.add("   "));
    }
}