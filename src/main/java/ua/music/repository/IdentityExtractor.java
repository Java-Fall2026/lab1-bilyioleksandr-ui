package ua.music.repository;

/** Extracts a unique identity string from an entity. */
@FunctionalInterface
public interface IdentityExtractor<T> {

    String identityOf(T item);
}