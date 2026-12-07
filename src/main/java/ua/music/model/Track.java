package ua.music.model;

import ua.music.util.ValidationHelper;

import java.util.Comparator;
import java.util.Objects;

public record Track(String isrcCode, Album album, String title, int durationSeconds, int trackNumber)
        implements Comparable<Track> {

    private static final Comparator<Track> NATURAL_ORDER = Comparator
            .comparingInt(Track::durationSeconds)
            .thenComparingInt(Track::trackNumber)
            .thenComparing(Track::title)
            .thenComparing(track -> track.album().upcCode())
            .thenComparing(Track::isrcCode);

    public Track {
        ValidationHelper.requireNonBlank(isrcCode, "isrcCode");
        Objects.requireNonNull(album, "album cannot be null");
        ValidationHelper.requireNonBlank(title, "title");

        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("durationSeconds must be positive");
        }
        if (trackNumber <= 0) {
            throw new IllegalArgumentException("trackNumber must be positive");
        }
    }

    @Override
    public int compareTo(Track other) {
        Objects.requireNonNull(other, "Cannot compare Track with null");
        return NATURAL_ORDER.compare(this, other);
    }
}
