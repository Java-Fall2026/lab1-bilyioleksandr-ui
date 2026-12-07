package ua.music.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ValidAlbumReleaseValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAlbumRelease {

    String message() default "Дата релізу альбому не може бути раніше року дебюту виконавця";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}