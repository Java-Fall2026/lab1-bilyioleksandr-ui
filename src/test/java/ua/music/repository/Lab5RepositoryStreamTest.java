package ua.music.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.music.model.Album;
import ua.music.model.Artist;
import ua.music.model.MusicGenre;
import ua.music.model.Track;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab5RepositoryStreamTest {

    private ArtistRepository artistRepo;
    private TrackRepository trackRepo;

    private Artist beatles;
    private Artist daftPunk;
    private Artist radiohead;
    private Artist justice;

    private Track comeTogether;
    private Track something;
    private Track harderBetterFaster;
    private Track oneMoreTime;
    private Track karmaPolice;
    private Track stress;

    @BeforeEach
    void setUp() {
        artistRepo = new ArtistRepository();
        trackRepo = new TrackRepository();

        beatles = new Artist("ART-001", "The Beatles", "UK", 1960);
        daftPunk = new Artist("ART-005", "Daft Punk", "France", 1993);
        radiohead = new Artist("ART-003", "Radiohead", "UK", 1985);
        justice = new Artist("ART-004", "Justice", "France", 2003);

        artistRepo.addAll(List.of(beatles, daftPunk, radiohead, justice));

        Album abbeyRoad = new Album("UPC-001", "Abbey Road", beatles, MusicGenre.ROCK, LocalDate.of(1969, 9, 26));
        Album discovery = new Album("UPC-002", "Discovery", daftPunk, MusicGenre.ELECTRONIC, LocalDate.of(2001, 3, 12));
        Album okComputer = new Album("UPC-003", "OK Computer", radiohead, MusicGenre.ROCK, LocalDate.of(1997, 5, 21));
        Album cross = new Album("UPC-004", "Cross", justice, MusicGenre.ELECTRONIC, LocalDate.of(2007, 6, 11));

        comeTogether = new Track("ISRC-001", abbeyRoad, "Come Together", 259, 1);
        something = new Track("ISRC-002", abbeyRoad, "Something", 183, 2);
        harderBetterFaster = new Track("ISRC-003", discovery, "Harder, Better, Faster, Stronger", 224, 2);
        oneMoreTime = new Track("ISRC-004", discovery, "One More Time", 320, 1);
        karmaPolice = new Track("ISRC-005", okComputer, "Karma Police", 264, 6);
        stress = new Track("ISRC-006", cross, "Stress", 298, 7);

        trackRepo.addAll(List.of(
                comeTogether,
                something,
                harderBetterFaster,
                oneMoreTime,
                karmaPolice,
                stress
        ));
    }

    @Test
    @DisplayName("Collections.sort should order artists according to natural Comparable order")
    void collectionsSortUsesNaturalOrder() {
        List<Artist> mutableCopy = new ArrayList<>(artistRepo.findAll());
        Collections.sort(mutableCopy);

        assertEquals(
                List.of(daftPunk, justice, radiohead, beatles),
                mutableCopy
        );
    }

    @Test
    @DisplayName("Artist compareTo should be consistent with equals")
    void artistCompareToMatchesEquals() {
        Artist copy = new Artist("ART-001", "The Beatles", "UK", 1960);

        assertAll(
                () -> assertTrue(beatles.equals(copy)),
                () -> assertEquals(0, beatles.compareTo(copy)),
                () -> assertTrue(beatles.compareTo(daftPunk) > 0),
                () -> assertTrue(daftPunk.compareTo(beatles) < 0)
        );
    }

    @Test
    @DisplayName("Multi-level comparator should sort artists by debutYear DESC then stageName ASC")
    void multiLevelArtistComparatorSortsProperly() {
        List<Artist> sorted = artistRepo.findAllSortedByDebutYearDescThenStageName();

        assertEquals(
                List.of(justice, daftPunk, radiohead, beatles),
                sorted
        );
    }

    @Test
    @DisplayName("findAllSortedByIdentity should support both ASC and DESC sort orders")
    void findAllSortedByIdentitySupportsAscAndDesc() {
        List<Artist> asc = artistRepo.findAllSortedByIdentity(SortOrder.ASC);
        List<Artist> desc = artistRepo.findAllSortedByIdentity(SortOrder.DESC);

        assertAll(
                () -> assertEquals(List.of("ART-001", "ART-003", "ART-004", "ART-005"),
                        asc.stream().map(Artist::artistCode).toList()),
                () -> assertEquals(List.of("ART-005", "ART-004", "ART-003", "ART-001"),
                        desc.stream().map(Artist::artistCode).toList())
        );
    }

    @Test
    @DisplayName("Double comparator should compare decimal values accurately")
    void doubleComparatorComparesDecimalValues() {
        Comparator<MusicGenre> byMultiplier = Comparator.comparingDouble(MusicGenre::getPopularityMultiplier);

        assertAll(
                () -> assertTrue(byMultiplier.compare(MusicGenre.CLASSICAL, MusicGenre.POP) < 0),
                () -> assertTrue(byMultiplier.compare(MusicGenre.POP, MusicGenre.JAZZ) > 0),
                () -> assertEquals(0, byMultiplier.compare(MusicGenre.JAZZ, MusicGenre.JAZZ))
        );
    }

    @Test
    @DisplayName("TreeSet with comparator inconsistent with equals drops duplicates by key")
    void treeSetWithInconsistentComparatorDropsDuplicatesByKey() {
        Set<Artist> treeSetByCountry = new TreeSet<>(Comparator.comparing(Artist::country));
        treeSetByCountry.add(beatles);
        treeSetByCountry.add(radiohead);
        treeSetByCountry.add(daftPunk);

        List<Artist> actualElements = List.copyOf(treeSetByCountry);

        assertAll(
                () -> assertEquals(2, actualElements.size()),
                () -> assertTrue(actualElements.contains(beatles)),
                () -> assertTrue(actualElements.contains(daftPunk)),
                () -> assertFalse(actualElements.contains(radiohead))
        );
    }

    @Test
    @DisplayName("Search by text and inclusive range should respect boundary values")
    void searchByTextAndInclusiveRange() {
        List<Track> byRange = trackRepo.searchByDurationRange(183, 259);
        List<Track> byTitle = trackRepo.searchByTitleContaining("more");

        assertAll(
                () -> assertEquals(List.of(something, harderBetterFaster, comeTogether), byRange),
                () -> assertEquals(List.of(oneMoreTime), byTitle)
        );
    }

    @Test
    @DisplayName("Search with two combined conditions should filter accurately")
    void searchWithCombinedConditions() {
        List<Track> matches = trackRepo.searchByGenreAndMinDuration(MusicGenre.ELECTRONIC, 250);

        assertEquals(List.of(oneMoreTime, stress), matches);
    }

    @Test
    @DisplayName("Stream distinct, sorted, and limit pipeline should cap result count")
    void streamDistinctSortedAndLimitPipeline() {
        List<String> albumTitles = trackRepo.findDistinctAlbumTitlesLongerThan(200, 2);

        assertEquals(List.of("Abbey Road", "Cross"), albumTitles);
    }

    @Test
    @DisplayName("findFirst should return present Optional when found and empty Optional when absent")
    void findFirstReturnsExpectedOptional() {
        Optional<Track> found = trackRepo.findFirstByTitle("karma police");
        Optional<Track> missing = trackRepo.findFirstByTitle("Does Not Exist");

        assertAll(
                () -> assertTrue(found.isPresent()),
                () -> assertEquals(karmaPolice, found.orElseThrow()),
                () -> assertTrue(missing.isEmpty())
        );
    }

    @Test
    @DisplayName("Grouping and summary statistics should aggregate repository items properly")
    void groupingAndSummaryStatisticsWork() {
        Map<MusicGenre, List<Track>> grouped = trackRepo.groupByGenre();
        IntSummaryStatistics stats = trackRepo.durationStatistics();

        assertAll(
                () -> assertEquals(3, grouped.get(MusicGenre.ROCK).size()),
                () -> assertEquals(3, grouped.get(MusicGenre.ELECTRONIC).size()),
                () -> assertEquals(6, stats.getCount()),
                () -> assertEquals(183, stats.getMin()),
                () -> assertEquals(320, stats.getMax()),
                () -> assertEquals(1548, stats.getSum())
        );
    }

    @Test
    @DisplayName("Reusing an already consumed stream should throw IllegalStateException")
    void reusingConsumedStreamThrowsIllegalStateException() {
        Stream<Track> stream = trackRepo.stream();
        assertEquals(6L, stream.count());

        assertThrows(IllegalStateException.class, stream::count);
    }
}