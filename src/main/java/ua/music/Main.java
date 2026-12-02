package ua.music;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.model.Album;
import ua.music.model.Artist;
import ua.music.model.MusicGenre;
import ua.music.model.Track;
import ua.music.repository.DuplicateIdentityException;
import ua.music.repository.GenericRepository;
import ua.music.util.ArtistCsvLoader;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;

import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.out.println(" 1. Record Creation & Component Access");
        Artist artist = new Artist("ART-001", "Daft Punk", "France", 1993);
        System.out.println("Artist name: " + artist.stageName() + ", Country: " + artist.country());

        Album album = new Album("UPC-123456789", "Discovery", artist, MusicGenre.ELECTRONIC, LocalDate.of(2001, 3, 12));
        System.out.println("Album title: " + album.title() + ", Genre: " + album.genre());

        // 1. Three repositories for three domain types with lambda extractors
        GenericRepository<Artist> artistRepo = new GenericRepository<>(Artist.class, Artist::artistCode);
        GenericRepository<Album> albumRepo = new GenericRepository<>(Album.class, Album::upcCode);
        GenericRepository<Track> trackRepo = new GenericRepository<>(Track.class, Track::isrcCode);

        Artist beatles = new Artist("ART-001", "The Beatles", "UK", 1960);
        Artist daftPunk = new Artist("ART-005", "Daft Punk", "France", 1993);
        artistRepo.add(beatles);
        artistRepo.add(daftPunk);

        Album abbeyRoad = new Album("UPC-001", "Abbey Road", beatles, MusicGenre.ROCK, LocalDate.of(1969, 9, 26));
        albumRepo.add(abbeyRoad);

        System.out.println("\n 2. Enum Features (values(), custom fields, valueOf exception)");
        System.out.println("All available genres: " + Arrays.toString(MusicGenre.values()));
        System.out.println("Popularity multiplier for ELECTRONIC: " + MusicGenre.ELECTRONIC.getPopularityMultiplier());

        try {
            MusicGenre.valueOf("ROCKNROLL");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception for invalid enum value: " + e.getMessage());
        }

        System.out.println("\n 3. Switch Expressions Demonstration");
        System.out.println("Multiplier from switch for ROCK: " + MusicUtils.getGenreMultiplier(MusicGenre.ROCK));
        System.out.println("Subscription perk from switch: " + MusicUtils.getSubscriptionPerk("premium"));

        System.out.println("\n 4. Record Validation (IllegalArgumentException)");
        try {
            new Artist("ART-002", "Bad Artist", "USA", 1850);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught validation exception (debut year): " + e.getMessage());
        }

        System.out.println("\n 5. Record equals() and hashCode()");
        Artist artistDuplicate = new Artist("ART-001", "Daft Punk", "France", 1993);
        System.out.println("artist.equals(artistDuplicate): " + artist.equals(artistDuplicate));
        System.out.println("artist.hashCode() == artistDuplicate.hashCode(): " + (artist.hashCode() == artistDuplicate.hashCode()));

        System.out.println("\n 6. Generated toString() Output");
        MusicUser user = new MusicUser("user@gmail.com", "Alex", "premium");
        System.out.println("User toString: " + user);

        System.out.println("\n 3. Comparison: == vs equals");
        Artist artistCopy = new Artist("ART-001", "Daft Punk Duplicate", "France", 1993);
        System.out.println("artist == artistCopy : " + (artist == artistCopy));
        System.out.println("artist.equals(artistCopy) : " + artist.equals(artistCopy));

        System.out.println("\n 4. BaseEntity createdAt field");
        System.out.println("Track creation timestamp: " + track.getCreatedAt());

        System.out.println("\n 5. MusicUtils Calculations");
        System.out.println("Formatted track duration: " + MusicUtils.formatDuration(track));
        System.out.println("Album age (years): " + MusicUtils.trackAgeYears(track));

        Track comeTogether = new Track("ISRC-001", abbeyRoad, "Come Together", 259, 1);
        trackRepo.add(comeTogether);

        System.out.println("=== 1. Пошук за identity (знайдено та не знайдено) ===");
        System.out.println("Пошук ART-001: " + artistRepo.findByIdentity("ART-001"));
        System.out.println("Пошук ART-999: " + artistRepo.findByIdentity("ART-999"));
        System.out.println("Пошук UPC-001: " + albumRepo.findByIdentity("UPC-001"));
        System.out.println("Пошук ISRC-001: " + trackRepo.findByIdentity("ISRC-001"));

        // 2. Populate repository from Lab 3 CSV (which now contains a duplicate ART-001)
        System.out.println("\n=== 2. Наповнення репозиторію з CSV ===");
        ArtistCsvLoader csvLoader = new ArtistCsvLoader();
        List<Artist> loadedArtists = csvLoader.loadArtists(Path.of("data/artists.csv"));
        GenericRepository<Artist> csvArtistRepo = new GenericRepository<>(Artist.class, Artist::artistCode);

        for (Artist artist : loadedArtists) {
            boolean added = csvArtistRepo.addIfAbsent(artist);
            if (!added) {
                System.out.println("Пропущено дублікат із CSV: " + artist.artistCode());
            }
        }
        System.out.println("Кількість унікальних артистів після CSV: " + csvArtistRepo.size());

        // 3. Duplicate handling: add() vs addIfAbsent()
        System.out.println("\n=== 3. Дублікати через add() та addIfAbsent() ===");
        boolean addedAgain = artistRepo.addIfAbsent(beatles);
        System.out.println("addIfAbsent для наявного ART-001 повернув: " + addedAgain);

        try {
            artistRepo.add(beatles);
        } catch (DuplicateIdentityException ex) {
            log.error("Duplicate caught in Main for identity '{}': {}", ex.getIdentity(), ex.getMessage());
            System.out.println("add() кинув виняток: " + ex.getMessage());
        }

        // 4. Removing existing and missing elements
        System.out.println("\n=== 4. Видалення елементів ===");
        boolean removedExisting = artistRepo.removeByIdentity("ART-005");
        boolean removedMissing = artistRepo.removeByIdentity("ART-999");
        System.out.println("Видалено ART-005: " + removedExisting);
        System.out.println("Видалено ART-999: " + removedMissing);
    }
}