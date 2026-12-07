package ua.music;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.music.loader.DataLoader;
import ua.music.loader.LoadResult;
import ua.music.model.Album;
import ua.music.model.Artist;
import ua.music.model.MusicGenre;
import ua.music.repository.ArtistRepository;
import ua.music.repository.GenericRepository;
import ua.music.storage.DataFormat;
import ua.music.storage.FileStorage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab6SerializationAndValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void saveAndLoadArtistsJsonRoundTrip(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("artists.json");
        FileStorage<Artist> storage = new FileStorage<>(Artist.class);

        List<Artist> expected = List.of(
                new Artist("ART-01", "Okean Elzy", "Ukraine", 1994),
                new Artist("ART-02", "Radiohead", "United Kingdom", 1985)
        );

        storage.save(file, expected);
        List<Artist> actual = storage.load(file);

        assertEquals(expected, actual);
    }

    @Test
    void saveAndLoadAlbumsYamlPreservesIsoDate(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("albums.yaml");
        FileStorage<Album> storage = new FileStorage<>(Album.class);

        Artist artist = new Artist("ART-06", "Go_A", "Ukraine", 2012);
        Album album = new Album("ALB-06", "Idhi My Nochi", artist, MusicGenre.ELECTRONIC, LocalDate.of(2016, 11, 2));
        List<Album> expected = List.of(album);

        storage.save(file, expected);
        String rawContent = Files.readString(file, StandardCharsets.UTF_8);
        List<Album> actual = storage.load(file);

        assertTrue(rawContent.contains("2016-11-02"));
        assertEquals(expected, actual);
    }

    @Test
    void dataFormatResolvesExtensionsAndRejectsUnsupported() {
        assertEquals(DataFormat.JSON, DataFormat.fromPath(Path.of("data.json")));
        assertEquals(DataFormat.YAML, DataFormat.fromPath(Path.of("data.yaml")));
        assertEquals(DataFormat.YAML, DataFormat.fromPath(Path.of("data.yml")));
        assertThrows(IllegalArgumentException.class, () -> DataFormat.fromPath(Path.of("data.xml")));
    }

    @Test
    void validArtistHasNoViolations() {
        Artist artist = new Artist("ART-10", "Miles Davis", "United States", 1944);
        Set<ConstraintViolation<Artist>> violations = validator.validate(artist);
        assertTrue(violations.isEmpty());
    }

    @Test
    void invalidArtistCollectsMultipleViolations() {
        Artist invalid = new Artist("", "A", "U", 1800);
        Set<ConstraintViolation<Artist>> violations = validator.validate(invalid);
        assertTrue(violations.size() >= 3);
    }

    @Test
    void validAlbumHasNoViolations() {
        Artist artist = new Artist("ART-01", "Okean Elzy", "Ukraine", 1994);
        Album album = new Album("ALB-01", "Gloria", artist, MusicGenre.ROCK, LocalDate.of(2005, 5, 16));
        Set<ConstraintViolation<Album>> violations = validator.validate(album);
        assertTrue(violations.isEmpty());
    }

    @Test
    void albumFutureDateTriggersPastOrPresentViolation() {
        Artist artist = new Artist("ART-01", "Okean Elzy", "Ukraine", 1994);
        Album futureAlbum = new Album("ALB-02", "Future", artist, MusicGenre.ROCK, LocalDate.now().plusDays(5));
        Set<ConstraintViolation<Album>> violations = validator.validate(futureAlbum);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("releaseDate")));
    }

    @Test
    void albumReleaseBeforeArtistDebutTriggersCrossFieldViolation() {
        Artist artist = new Artist("ART-06", "Go_A", "Ukraine", 2012);
        Album earlyAlbum = new Album("ALB-07", "Too Early", artist, MusicGenre.ELECTRONIC, LocalDate.of(2000, 1, 1));
        Set<ConstraintViolation<Album>> violations = validator.validate(earlyAlbum);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("раніше року дебюту")));
    }

    @Test
    void albumReleaseInDebutYearPassesCrossFieldValidation() {
        Artist artist = new Artist("ART-06", "Go_A", "Ukraine", 2012);
        Album debutYearAlbum = new Album("ALB-08", "Debut Year", artist, MusicGenre.ELECTRONIC, LocalDate.of(2012, 9, 10));
        Set<ConstraintViolation<Album>> violations = validator.validate(debutYearAlbum);

        assertTrue(violations.isEmpty());
    }

    @Test
    void loaderAddsValidAndRejectsInvalidWithRecordNumber(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("mixed-artists.json");
        String json = """
                [
                  {"artistCode": "ART-01", "stageName": "Okean Elzy", "country": "Ukraine", "debutYear": 1994},
                  {"artistCode": "", "stageName": "Invalid Artist", "country": "Ukraine", "debutYear": 2000},
                  {"artistCode": "ART-02", "stageName": "DakhaBrakha", "country": "Ukraine", "debutYear": 2004}
                ]
                """;
        Files.writeString(file, json, StandardCharsets.UTF_8);

        ArtistRepository repo = new ArtistRepository();
        DataLoader<Artist> loader = new DataLoader<>(new FileStorage<>(Artist.class), validator);
        LoadResult result = loader.loadIntoRepository(file, repo);

        assertEquals(3, result.readCount());
        assertEquals(2, result.addedCount());
        assertFalse(result.rejected().isEmpty());
        assertTrue(result.rejected().stream().allMatch(r -> r.recordNumber() == 2));
    }

    @Test
    void loaderRejectsDuplicateIdentity(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("dup-artists.json");
        String json = """
                [
                  {"artistCode": "ART-01", "stageName": "Okean Elzy", "country": "Ukraine", "debutYear": 1994},
                  {"artistCode": "ART-01", "stageName": "Okean Elzy", "country": "Ukraine", "debutYear": 1994}
                ]
                """;
        Files.writeString(file, json, StandardCharsets.UTF_8);

        GenericRepository<Artist> repo = new GenericRepository<>(Artist.class, Artist::artistCode);
        DataLoader<Artist> loader = new DataLoader<>(new FileStorage<>(Artist.class), validator);
        LoadResult result = loader.loadIntoRepository(file, repo);

        assertEquals(2, result.readCount());
        assertEquals(1, result.addedCount());
        assertEquals(1, result.rejectedCount());
        assertEquals(2, result.rejected().get(0).recordNumber());
    }

    @Test
    void loaderHandlesMalformedFileGracefully(@TempDir Path tempDir) throws IOException {
        Path brokenFile = tempDir.resolve("malformed.json");
        Files.writeString(brokenFile, "[ {\"artistCode\": \"ART-01\", ", StandardCharsets.UTF_8);

        ArtistRepository repo = new ArtistRepository();
        DataLoader<Artist> loader = new DataLoader<>(new FileStorage<>(Artist.class), validator);
        LoadResult result = loader.loadIntoRepository(brokenFile, repo);

        assertEquals(0, result.addedCount());
        assertEquals(1, result.rejectedCount());
        assertEquals("file", result.rejected().get(0).field());
    }
}