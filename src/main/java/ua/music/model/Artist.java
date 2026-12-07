package ua.music.model;

import ua.music.util.ValidationHelper;

import java.util.Comparator;
import java.util.Objects;

public record Artist(String artistCode, String stageName, String country, int debutYear)
        implements Comparable<Artist> {

    private static final Comparator<Artist> NATURAL_ORDER = Comparator
            .comparing(Artist::stageName)
            .thenComparing(Artist::artistCode)
            .thenComparing(Artist::country)
            .thenComparingInt(Artist::debutYear);

    public Artist {
        ValidationHelper.requireNonBlank(artistCode, "artistCode");
        ValidationHelper.requireNonBlank(stageName, "stageName");
        ValidationHelper.requireNonBlank(country, "country");
        ValidationHelper.requireInRange(debutYear, 1900, 2026, "debutYear");
    }

    @Override
    public int compareTo(Artist other) {
        Objects.requireNonNull(other, "Cannot compare Artist with null");
        return NATURAL_ORDER.compare(this, other);
    }
}