package ua.music.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.model.Artist;
import ua.music.model.InvalidDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads {@link Artist} records from a UTF-8 CSV file.
 */
public class ArtistCsvLoader {

    private static final Logger log = LoggerFactory.getLogger(ArtistCsvLoader.class);

    /**
     * Reads artists from a CSV file, skipping malformed lines after logging warnings.
     *
     * @param csvPath path to the CSV file
     * @return list of valid {@link Artist} instances
     */
    public List<Artist> loadArtists(Path csvPath) {
        List<Artist> artists = new ArrayList<>();
        log.info("Starting to load artists from {}", csvPath);

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                log.warn("CSV file {} is empty", csvPath);
                return artists;
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                try {
                    Artist artist = parseLine(line, lineNumber);
                    artists.add(artist);
                    log.info("Loaded artist at line {}: {}", lineNumber, artist);
                } catch (InvalidDataException ex) {
                    log.warn("Skipping invalid row at line {}: {}", lineNumber, ex.getMessage());
                }
            }

            log.info("Successfully loaded {} artists from {}", artists.size(), csvPath);
        } catch (IOException ex) {
            log.error("Failed to read CSV file {}: {}", csvPath, ex.getMessage(), ex);
        } finally {
            log.info("Finished file reading attempt for {}", csvPath);
        }

        return artists;
    }

    private Artist parseLine(String line, int lineNumber) throws InvalidDataException {
        String[] parts = line.split(",", -1);
        if (parts.length != 4) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": expected 4 columns, got " + parts.length
            );
        }

        String artistCode = parts[0].trim();
        String stageName = parts[1].trim();
        String country = parts[2].trim();
        String debutYearRaw = parts[3].trim();

        try {
            int debutYear = Integer.parseInt(debutYearRaw);
            return new Artist(artistCode, stageName, country, debutYear);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": invalid artist data - " + ex.getMessage(),
                    ex
            );
        }
    }
}