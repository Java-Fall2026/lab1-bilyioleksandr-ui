package ua.music.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.model.Artist;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ArtistRepository extends GenericRepository<Artist> {
    private static final Logger log = LoggerFactory.getLogger(ArtistRepository.class);

    public ArtistRepository() {
        super(Artist.class, Artist::artistCode);
    }

    public List<Artist> findAllSortedByStageName() {
        List<Artist> result = findAllSorted(Comparator.comparing(Artist::stageName));
        log.info("Sorted artists by stage name: returned {} item(s)", result.size());
        return result;
    }

    public List<Artist> findAllSortedByDebutYearDescThenStageName() {
        Comparator<Artist> comparator = Comparator
                .comparingInt(Artist::debutYear)
                .reversed()
                .thenComparing(Artist::stageName);
        List<Artist> result = findAllSorted(comparator);
        log.info("Sorted artists by debutYear DESC then stageName ASC: returned {} item(s)", result.size());
        return result;
    }

    public List<Artist> searchByStageNameContaining(String query) {
        if (query == null || query.isBlank()) {
            log.warn("Artist search by stage name invoked with null or blank query");
            return List.of();
        }
        String normalized = query.trim().toLowerCase();
        List<Artist> matches = stream()
                .filter(artist -> artist.stageName().toLowerCase().contains(normalized))
                .sorted(Comparator.comparing(Artist::stageName))
                .distinct()
                .toList();
        logSearchResult("stageName contains '" + query + "'", matches.size());
        return matches;
    }

    public List<Artist> searchByDebutYearRange(int minYear, int maxYear) {
        if (minYear > maxYear) {
            log.error("Invalid debut year range: minYear ({}) > maxYear ({})", minYear, maxYear);
            throw new IllegalArgumentException("minYear must not be greater than maxYear");
        }
        List<Artist> matches = stream()
                .filter(artist -> artist.debutYear() >= minYear && artist.debutYear() <= maxYear)
                .sorted(Comparator.comparingInt(Artist::debutYear))
                .toList();
        logSearchResult("debutYear in [" + minYear + ", " + maxYear + "]", matches.size());
        return matches;
    }

    public List<Artist> searchByCountryAndMinDebutYear(String country, int minDebutYear) {
        if (country == null || country.isBlank()) {
            log.warn("Artist search by country and debut year invoked with blank country");
            return List.of();
        }
        String normalizedCountry = country.trim().toLowerCase();
        List<Artist> matches = stream()
                .filter(artist -> artist.country().toLowerCase().equals(normalizedCountry))
                .filter(artist -> artist.debutYear() >= minDebutYear)
                .sorted(Comparator.comparing(Artist::stageName))
                .toList();
        logSearchResult("country='" + country + "' and debutYear>=" + minDebutYear, matches.size());
        return matches;
    }

    public Optional<Artist> findFirstByStageName(String stageName) {
        if (stageName == null || stageName.isBlank()) {
            log.warn("findFirstByStageName called with null or blank stageName");
            return Optional.empty();
        }
        Optional<Artist> found = stream()
                .filter(artist -> artist.stageName().equalsIgnoreCase(stageName.trim()))
                .findFirst();
        if (found.isEmpty()) {
            log.warn("No artist found with stageName '{}'", stageName);
        } else {
            log.info("Found first artist with stageName '{}'", stageName);
        }
        return found;
    }

    public Map<String, List<Artist>> groupByCountry() {
        Map<String, List<Artist>> grouped = stream()
                .collect(Collectors.groupingBy(Artist::country));
        log.info("Grouped {} artist(s) into {} country group(s)", size(), grouped.size());
        return grouped;
    }

    public Map<String, Long> countByCountry() {
        Map<String, Long> counts = stream()
                .collect(Collectors.groupingBy(Artist::country, Collectors.counting()));
        log.info("Counted artists across {} country group(s)", counts.size());
        return counts;
    }

    public Optional<Integer> findEarliestDebutYear() {
        Optional<Integer> earliest = stream()
                .map(Artist::debutYear)
                .reduce(Integer::min);
        log.info("Computed earliest debut year: {}", earliest.map(String::valueOf).orElse("none (empty repository)"));
        return earliest;
    }

    private void logSearchResult(String criteria, int count) {
        if (count == 0) {
            log.warn("Search by {} returned 0 matches", criteria);
        } else {
            log.info("Search by {} returned {} match(es)", criteria, count);
        }
    }
}