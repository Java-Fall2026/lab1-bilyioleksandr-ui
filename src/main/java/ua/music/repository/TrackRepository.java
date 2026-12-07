package ua.music.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.model.MusicGenre;
import ua.music.model.Track;

import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrackRepository extends GenericRepository<Track> {
    private static final Logger log = LoggerFactory.getLogger(TrackRepository.class);

    public TrackRepository() {
        super(Track.class, Track::isrcCode);
    }

    public List<Track> findAllSortedByDuration() {
        List<Track> result = findAllSorted(Comparator.comparingInt(Track::durationSeconds));
        log.info("Sorted tracks by duration ascending: returned {} item(s)", result.size());
        return result;
    }

    public List<Track> findAllSortedByGenreThenDurationDesc() {
        Comparator<Track> comparator = Comparator
                .comparing((Track t) -> t.album().genre().name())
                .thenComparing(Comparator.comparingInt(Track::durationSeconds).reversed());
        List<Track> result = findAllSorted(comparator);
        log.info("Sorted tracks by genre ASC then duration DESC: returned {} item(s)", result.size());
        return result;
    }

    public List<Track> searchByTitleContaining(String titlePart) {
        if (titlePart == null || titlePart.isBlank()) {
            log.warn("Track search by title invoked with null or blank query");
            return List.of();
        }
        String normalized = titlePart.trim().toLowerCase();
        List<Track> matches = stream()
                .filter(track -> track.title().toLowerCase().contains(normalized))
                .sorted(Comparator.comparing(Track::title))
                .distinct()
                .toList();
        logSearchResult("title contains '" + titlePart + "'", matches.size());
        return matches;
    }

    public List<Track> searchByDurationRange(int minSeconds, int maxSeconds) {
        if (minSeconds > maxSeconds) {
            log.error("Invalid duration range: minSeconds ({}) > maxSeconds ({})", minSeconds, maxSeconds);
            throw new IllegalArgumentException("minSeconds must not be greater than maxSeconds");
        }
        List<Track> matches = stream()
                .filter(track -> track.durationSeconds() >= minSeconds && track.durationSeconds() <= maxSeconds)
                .sorted(Comparator.comparingInt(Track::durationSeconds))
                .toList();
        logSearchResult("duration in [" + minSeconds + ", " + maxSeconds + "]s", matches.size());
        return matches;
    }

    public List<Track> searchByGenreAndMinDuration(MusicGenre genre, int minDurationSeconds) {
        if (genre == null) {
            log.warn("Track search by genre and duration invoked with null genre");
            return List.of();
        }
        List<Track> matches = stream()
                .filter(track -> track.album().genre() == genre)
                .filter(track -> track.durationSeconds() >= minDurationSeconds)
                .sorted(Comparator.comparing(Track::title))
                .toList();
        logSearchResult("genre=" + genre + " and duration>=" + minDurationSeconds + "s", matches.size());
        return matches;
    }

    public List<String> findDistinctAlbumTitlesLongerThan(int minSeconds, int limit) {
        if (limit < 0) {
            log.error("Negative limit {} passed to findDistinctAlbumTitlesLongerThan", limit);
            throw new IllegalArgumentException("limit must not be negative");
        }
        List<String> titles = stream()
                .filter(track -> track.durationSeconds() > minSeconds)
                .map(track -> track.album().title())
                .distinct()
                .sorted()
                .limit(limit)
                .toList();
        log.info("Found {} distinct album title(s) with tracks > {}s (limit={})", titles.size(), minSeconds, limit);
        return titles;
    }

    public Optional<Track> findFirstByTitle(String title) {
        if (title == null || title.isBlank()) {
            log.warn("findFirstByTitle called with null or blank title");
            return Optional.empty();
        }
        Optional<Track> found = stream()
                .filter(track -> track.title().equalsIgnoreCase(title.trim()))
                .findFirst();
        if (found.isEmpty()) {
            log.warn("No track found with title '{}'", title);
        } else {
            log.info("Found first track with title '{}'", title);
        }
        return found;
    }

    public Map<MusicGenre, List<Track>> groupByGenre() {
        Map<MusicGenre, List<Track>> grouped = stream()
                .collect(Collectors.groupingBy(track -> track.album().genre()));
        log.info("Grouped {} track(s) into {} genre group(s)", size(), grouped.size());
        return grouped;
    }

    public Map<MusicGenre, Double> averageDurationByGenre() {
        Map<MusicGenre, Double> averages = stream()
                .collect(Collectors.groupingBy(
                        track -> track.album().genre(),
                        Collectors.averagingInt(Track::durationSeconds)
                ));
        log.info("Calculated average duration across {} genre group(s)", averages.size());
        return averages;
    }

    public IntSummaryStatistics durationStatistics() {
        IntSummaryStatistics stats = stream()
                .mapToInt(Track::durationSeconds)
                .summaryStatistics();
        log.info("Aggregated track duration stats: count={}, sum={}, min={}, max={}",
                stats.getCount(), stats.getSum(), stats.getMin(), stats.getMax());
        return stats;
    }

    private void logSearchResult(String criteria, int count) {
        if (count == 0) {
            log.warn("Search by {} returned 0 matches", criteria);
        } else {
            log.info("Search by {} returned {} match(es)", criteria, count);
        }
    }
}