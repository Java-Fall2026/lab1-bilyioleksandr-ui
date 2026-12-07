package ua.music.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Comparator;
import java.util.Objects;

public record Artist(
        @NotBlank(message = "Код виконавця не може бути порожнім")
        @Size(min = 2, max = 32, message = "Код виконавця має містити від 2 до 32 символів")
        String artistCode,

        @NotBlank(message = "Сценічне ім'я не може бути порожнім")
        @Size(min = 1, max = 100, message = "Сценічне ім'я має містити від 1 до 100 символів")
        String stageName,

        @NotBlank(message = "Країна не може бути порожньою")
        @Size(min = 2, max = 60, message = "Назва країни має містити від 2 до 60 символів")
        String country,

        @Min(value = 1900, message = "Рік дебюту не може бути меншим за 1900")
        @Max(value = 2026, message = "Рік дебюту не може бути більшим за 2026")
        int debutYear
) implements Comparable<Artist> {

    private static final Comparator<Artist> NATURAL_ORDER = Comparator
            .comparing(Artist::stageName)
            .thenComparing(Artist::artistCode)
            .thenComparing(Artist::country)
            .thenComparingInt(Artist::debutYear);

    @Override
    public int compareTo(Artist other) {
        if (other == null) {
            throw new IllegalArgumentException("Target artist must not be null");
        }
        return NATURAL_ORDER.compare(this, other);
    }
}