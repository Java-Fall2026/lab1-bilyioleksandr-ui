package ua.music;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.config.AppConfig;
import ua.music.loader.DataLoader;
import ua.music.loader.LoadResult;
import ua.music.loader.RejectedRecord;
import ua.music.model.Album;
import ua.music.model.Artist;
import ua.music.repository.ArtistRepository;
import ua.music.repository.GenericRepository;
import ua.music.storage.FileStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting Lab 6 demonstration");

        try {
            AppConfig config = AppConfig.fromClasspath("app.properties");
            Path artistsPath = config.getRequiredPath("artists.file");
            Path albumsPath = config.getRequiredPath("albums.file");
            Path brokenPath = config.getRequiredPath("broken.file");
            Path savedAlbumsPath = config.getRequiredPath("albums.saved.file");
            System.out.println(" 1. Конфігурація зчитана успішно");

            FileStorage<Artist> artistStorage = new FileStorage<>(Artist.class);
            FileStorage<Album> albumStorage = new FileStorage<>(Album.class);

            DataLoader<Artist> artistLoader = new DataLoader<>(artistStorage);
            DataLoader<Album> albumLoader = new DataLoader<>(albumStorage);

            ArtistRepository artistRepository = new ArtistRepository();
            GenericRepository<Album> albumRepository = new GenericRepository<>(Album.class, Album::upcCode);

            System.out.println("\n 2. Завантаження файлів даних та підсумок");
            LoadResult artistsResult = artistLoader.loadIntoRepository(artistsPath, artistRepository);
            printSummary("Виконавці (" + artistsPath + ")", artistsResult);

            LoadResult albumsResult = albumLoader.loadIntoRepository(albumsPath, albumRepository);
            printSummary("Альбоми (" + albumsPath + ")", albumsResult);

            System.out.println("\n 3. Відкинуті записи");
            printRejected(artistsPath.toString(), artistsResult);
            printRejected(albumsPath.toString(), albumsResult);

            System.out.println("\n 4. Спроба завантажити broken.json");
            LoadResult brokenResult = artistLoader.loadIntoRepository(brokenPath, artistRepository);
            printSummary("Битий файл (" + brokenPath + ")", brokenResult);
            printRejected(brokenPath.toString(), brokenResult);

            System.out.println("\n 5. Зміна вмісту репозиторію та збереження у новий файл");
            List<Album> currentAlbums = albumRepository.findAll();
            if (!currentAlbums.isEmpty()) {
                Album firstToRemove = currentAlbums.get(0);
                albumRepository.removeByIdentity(firstToRemove.upcCode());
                System.out.println("Видалено альбом з репозиторію: " + firstToRemove.upcCode() + " - " + firstToRemove.title());
            }
            List<Album> updatedAlbums = albumRepository.findAll();
            albumStorage.save(savedAlbumsPath, updatedAlbums);
            log.info("Saved {} albums to '{}'", updatedAlbums.size(), savedAlbumsPath);
            System.out.println("Збережено альбомів у новий файл: " + updatedAlbums.size() + " -> " + savedAlbumsPath);

            System.out.println("\n 6. Повторне завантаження збереженого файлу");
            List<Album> reloadedAlbums = albumStorage.load(savedAlbumsPath);
            boolean contentsMatch = updatedAlbums.equals(reloadedAlbums);
            log.info("Reloaded {} albums from '{}', contents match={}",
                    reloadedAlbums.size(), savedAlbumsPath, contentsMatch);
            System.out.println("Перечитано записів: " + reloadedAlbums.size()
                    + ", вміст збігається зі збереженим: " + contentsMatch);

            System.out.println("\n 7. Логування виконано через SLF4J (див. вивід логера вище)");
            log.info("Lab 6 demonstration completed successfully");
        } catch (IOException | IllegalArgumentException | IllegalStateException ex) {
            log.error("Demonstration failed: {}", ex.getMessage());
            System.out.println("Помилка виконання програми: " + ex.getMessage());
        }
    }

    private static void printSummary(String label, LoadResult result) {
        System.out.println(label
                + " -> прочитано: " + result.readCount()
                + ", додано: " + result.addedCount()
                + ", відкинуто: " + result.rejectedCount());
    }

    private static void printRejected(String sourceName, LoadResult result) {
        for (RejectedRecord item : result.rejected()) {
            System.out.println("[" + sourceName + "] запис #" + item.recordNumber()
                    + ", поле '" + item.field() + "': " + item.reason());
        }
    }
}