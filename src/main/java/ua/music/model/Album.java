package ua.music.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import ua.music.validation.ValidAlbumRelease;

import java.time.LocalDate;

@ValidAlbumRelease
public record Album(
        @NotBlank(message = "UPC-код альбому не може бути порожнім")
        @Size(min = 3, max = 32, message = "UPC-код альбому має містити від 3 до 32 символів")
        String upcCode,

        @NotBlank(message = "Назва альбому не може бути порожньою")
        @Size(min = 1, max = 120, message = "Назва альбому має містити від 1 до 120 символів")
        String title,

        @NotNull(message = "Виконавець альбому не може бути відсутнім")
        @Valid
        Artist artist,

        @NotNull(message = "Жанр альбому не може бути відсутнім")
        MusicGenre genre,

        @NotNull(message = "Дата релізу не може бути вказана як null")
        @PastOrPresent(message = "Дата релізу не може бути у майбутньому")
        LocalDate releaseDate
) {
}