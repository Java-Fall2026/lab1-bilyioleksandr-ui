package ua.music.repository;

import ua.music.model.Artist;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchBenchmark {

    private static final int ELEMENT_COUNT = 100_000;

    public static void main(String[] args) {
        List<Artist> artists = new ArrayList<>(ELEMENT_COUNT);
        Map<String, Artist> artistMap = HashMap.newHashMap(ELEMENT_COUNT);
        GenericRepository<Artist> repository = new GenericRepository<>(Artist.class, Artist::artistCode);

        for (int i = 0; i < ELEMENT_COUNT; i++) {
            String code = String.format("ART-%06d", i);
            Artist artist = new Artist(code, "Artist " + i, "Ukraine", 1990 + (i % 35));
            artists.add(artist);
            artistMap.put(code, artist);
            repository.add(artist);
        }

        String targetExisting = String.format("ART-%06d", ELEMENT_COUNT - 1);
        String targetMissing = "ART-999999";

        // Прогрів JVM перед замірами
        for (int i = 0; i < 1_000; i++) {
            linearSearch(artists, targetExisting);
            artistMap.get(targetExisting);
            repository.findByIdentity(targetExisting);
        }

        long linearExistingNs = measureLinearSearch(artists, targetExisting);
        long mapExistingNs = measureMapSearch(artistMap, targetExisting);
        long repoExistingNs = measureRepoSearch(repository, targetExisting);

        long linearMissingNs = measureLinearSearch(artists, targetMissing);
        long mapMissingNs = measureMapSearch(artistMap, targetMissing);
        long repoMissingNs = measureRepoSearch(repository, targetMissing);

        System.out.println("=== SearchBenchmark (" + ELEMENT_COUNT + " elements) ===");
        System.out.printf("Existing (%s): linear = %,d ns | HashMap = %,d ns | Repository = %,d ns%n",
                targetExisting, linearExistingNs, mapExistingNs, repoExistingNs);
        System.out.printf("Missing  (%s): linear = %,d ns | HashMap = %,d ns | Repository = %,d ns%n",
                targetMissing, linearMissingNs, mapMissingNs, repoMissingNs);
    }

    private static Artist linearSearch(List<Artist> list, String identity) {
        for (Artist artist : list) {
            if (artist.artistCode().equals(identity)) {
                return artist;
            }
        }
        return null;
    }

    private static long measureLinearSearch(List<Artist> list, String identity) {
        long start = System.nanoTime();
        Artist found = linearSearch(list, identity);
        long elapsed = System.nanoTime() - start;
        if (found == null && !identity.equals("ART-999999")) {
            throw new AssertionError("Expected to find " + identity);
        }
        return elapsed;
    }

    private static long measureMapSearch(Map<String, Artist> map, String identity) {
        long start = System.nanoTime();
        Artist found = map.get(identity);
        long elapsed = System.nanoTime() - start;
        if (found == null && !identity.equals("ART-999999")) {
            throw new AssertionError("Expected to find " + identity);
        }
        return elapsed;
    }

    private static long measureRepoSearch(GenericRepository<Artist> repo, String identity) {
        long start = System.nanoTime();
        var found = repo.findByIdentity(identity);
        long elapsed = System.nanoTime() - start;
        if (found.isEmpty() && !identity.equals("ART-999999")) {
            throw new AssertionError("Expected to find " + identity);
        }
        return elapsed;
    }
}