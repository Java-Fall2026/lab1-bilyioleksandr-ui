package ua.music.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.music.model.Album;

public class ValidAlbumReleaseValidator implements ConstraintValidator<ValidAlbumRelease, Album> {

    @Override
    public boolean isValid(Album album, ConstraintValidatorContext context) {
        if (album == null || album.artist() == null || album.releaseDate() == null) {
            return true;
        }
        return album.releaseDate().getYear() >= album.artist().debutYear();
    }
}