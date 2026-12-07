package ua.music.util;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.music.model.Artist;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArtistCsvLoaderTest {

    @Test
    void createsArtistAndValidatesDebutYearWithBeanValidator() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        Artist valid = new Artist("ART-001", "Daft Punk", "France", 1993);
        assertEquals("Daft Punk", valid.stageName());
        assertEquals(1993, valid.debutYear());
        assertTrue(validator.validate(valid).isEmpty());

        Artist invalidDebut = new Artist("ART-002", "Bad Artist", "USA", 1850);
        assertFalse(validator.validate(invalidDebut).isEmpty());
    }

    @Test
    void loadsArtistsFromCsv(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("artists.csv");
        String content = """
                artistCode,stageName,country,debutYear
                ART-001,The Beatles,UK,1960
                ART-002,Daft Punk,France,1993
                """;
        Files.writeString(csvFile, content, StandardCharsets.UTF_8);

        ArtistCsvLoader loader = new ArtistCsvLoader();
        List<Artist> result = loader.loadArtists(csvFile);

        assertEquals(2, result.size());
        assertEquals("The Beatles", result.get(0).stageName());
        assertEquals("Daft Punk", result.get(1).stageName());
    }

    @Test
    void returnsEmptyListWhenFileDoesNotExist(@TempDir Path tempDir) {
        Path missingFile = tempDir.resolve("no-such-file.csv");
        ArtistCsvLoader loader = new ArtistCsvLoader();

        List<Artist> result = loader.loadArtists(missingFile);

        assertTrue(result.isEmpty());
    }
}