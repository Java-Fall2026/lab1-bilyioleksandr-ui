package ua.music;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.model.Album;
import ua.music.model.Artist;
import ua.music.model.MusicGenre;
import ua.music.model.Track;
import ua.music.repository.ArtistRepository;
import ua.music.repository.SortOrder;
import ua.music.repository.TrackRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        ArtistRepository artistRepo = new ArtistRepository();
        TrackRepository trackRepo = new TrackRepository();

        Artist beatles = new Artist("ART-001", "The Beatles", "UK", 1960);
        Artist daftPunk = new Artist("ART-005", "Daft Punk", "France", 1993);
        Artist radiohead = new Artist("ART-003", "Radiohead", "UK", 1985);
        Artist justice = new Artist("ART-004", "Justice", "France", 2003);

        artistRepo.addAll(List.of(beatles, daftPunk, radiohead, justice));

        Album abbeyRoad = new Album("UPC-001", "Abbey Road", beatles, MusicGenre.ROCK, LocalDate.of(1969, 9, 26));
        Album discovery = new Album("UPC-002", "Discovery", daftPunk, MusicGenre.ELECTRONIC, LocalDate.of(2001, 3, 12));
        Album okComputer = new Album("UPC-003", "OK Computer", radiohead, MusicGenre.ROCK, LocalDate.of(1997, 5, 21));
        Album cross = new Album("UPC-004", "Cross", justice, MusicGenre.ELECTRONIC, LocalDate.of(2007, 6, 11));

        Track comeTogether = new Track("ISRC-001", abbeyRoad, "Come Together", 259, 1);
        Track something = new Track("ISRC-002", abbeyRoad, "Something", 183, 2);
        Track harderBetterFaster = new Track("ISRC-003", discovery, "Harder, Better, Faster, Stronger", 224, 2);
        Track oneMoreTime = new Track("ISRC-004", discovery, "One More Time", 320, 1);
        Track karmaPolice = new Track("ISRC-005", okComputer, "Karma Police", 264, 6);
        Track stress = new Track("ISRC-006", cross, "Stress", 298, 7);

        trackRepo.addAll(List.of(
                comeTogether,
                something,
                harderBetterFaster,
                oneMoreTime,
                karmaPolice,
                stress
        ));

        System.out.println(" 1. Наповнення репозиторіїв");
        System.out.println("Артистів у репозиторії: " + artistRepo.size());
        System.out.println("Треків у репозиторії: " + trackRepo.size());

        System.out.println("\n 2. Сортування за природним порядком та за критеріями");
        List<Artist> naturalArtists = artistRepo.findAllSorted(Comparator.naturalOrder());
        System.out.println("Артисти за природним порядком (stageName): " + naturalArtists);

        List<Artist> multiSortedArtists = artistRepo.findAllSortedByDebutYearDescThenStageName();
        System.out.println("Артисти (debutYear DESC, потім stageName ASC): " + multiSortedArtists);

        List<Track> tracksByGenreAndDuration = trackRepo.findAllSortedByGenreThenDurationDesc();
        System.out.println("Треки (жанр ASC, тривалість DESC): " + tracksByGenreAndDuration);

        System.out.println("\n 3. Сортування за ідентифікатором (ASC та DESC)");
        System.out.println("Артисти за ID (ASC): " + artistRepo.findAllSortedByIdentity(SortOrder.ASC));
        System.out.println("Артисти за ID (DESC): " + artistRepo.findAllSortedByIdentity(SortOrder.DESC));

        System.out.println("\n 4. Поведінка TreeSet із компаратором по країні");
        Set<Artist> artistsByCountryTreeSet = new TreeSet<>(Comparator.comparing(Artist::country));
        artistsByCountryTreeSet.add(beatles);
        artistsByCountryTreeSet.add(radiohead);
        artistsByCountryTreeSet.add(daftPunk);
        System.out.println("Очікували 3 різних артистів, але в TreeSet розмір: " + artistsByCountryTreeSet.size());
        System.out.println("Елементи в TreeSet: " + artistsByCountryTreeSet);

        System.out.println("\n 5. Пошук через Stream API");
        System.out.println("Пошук артистів з 'da' у назві: " + artistRepo.searchByStageNameContaining("da"));
        System.out.println("Артисти з дебютом 1980..2005: " + artistRepo.searchByDebutYearRange(1980, 2005));
        System.out.println("Артисти з UK та дебютом >= 1980: " + artistRepo.searchByCountryAndMinDebutYear("UK", 1980));

        System.out.println("Треки з 'time' у назві: " + trackRepo.searchByTitleContaining("time"));
        System.out.println("Треки тривалістю 200..300 сек: " + trackRepo.searchByDurationRange(200, 300));
        System.out.println("ELECTRONIC треки >= 250 сек: " + trackRepo.searchByGenreAndMinDuration(MusicGenre.ELECTRONIC, 250));
        System.out.println("До 2 унікальних альбомів із треками > 240 сек: " + trackRepo.findDistinctAlbumTitlesLongerThan(240, 2));

        System.out.println("\n 6. Пошук одного об'єкта та обробка відсутності");
        Optional<Track> foundTrack = trackRepo.findFirstByTitle("Karma Police");
        foundTrack.ifPresent(track -> System.out.println("Знайдено трек: " + track.title() + " (" + track.durationSeconds() + " сек)"));

        String missingMessage = trackRepo.findFirstByTitle("Non-Existent Track")
                .map(track -> "Знайдено: " + track.title())
                .orElse("Трек не знайдено — повернено безпечне значення за замовчуванням.");
        System.out.println(missingMessage);

        System.out.println("\n 7. Групування та агрегація");
        System.out.println("Кількість артистів по країнах: " + artistRepo.countByCountry());
        System.out.println("Найраніший рік дебюту: " + artistRepo.findEarliestDebutYear().orElse(-1));
        System.out.println("Треки за жанрами: " + trackRepo.groupByGenre());
        System.out.println("Середня тривалість по жанрах: " + trackRepo.averageDurationByGenre());
        System.out.println("Статистика тривалості треків: " + trackRepo.durationStatistics());

        System.out.println("\n 8. Спроба повторно використати вже спожитий стрім");
        Stream<Track> trackStream = trackRepo.stream();
        long totalTracks = trackStream.count();
        System.out.println("Перший прохід по стріму успішний, треків: " + totalTracks);

        try {
            long secondPass = trackStream.count();
            log.warn("Unexpected second stream traversal count: {}", secondPass);
        } catch (IllegalStateException ex) {
            log.warn("Caught expected IllegalStateException when reusing a consumed stream", ex);
            System.out.println("Повторне читання стріму перехоплено без падіння програми: " + ex.getMessage());
        }
    }
}