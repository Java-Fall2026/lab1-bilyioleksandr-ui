package ua.music.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);

    private final Class<T> type;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> storage = new LinkedHashMap<>();

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        this.type = Objects.requireNonNull(type, "Entity type must not be null");
        this.extractor = Objects.requireNonNull(extractor, "Identity extractor must not be null");
    }

    public void add(T item) {
        String identity = extractAndValidateIdentity(item);
        if (storage.containsKey(identity)) {
            log.warn("Rejected duplicate identity '{}' for {}", identity, type.getSimpleName());
            DuplicateIdentityException ex = new DuplicateIdentityException(identity, type.getSimpleName());
            log.error("Failed to add duplicate {} with identity '{}'", type.getSimpleName(), identity, ex);
            throw ex;
        }
        storage.put(identity, item);
        log.info("Added {} with identity '{}'", type.getSimpleName(), identity);
    }

    public boolean addIfAbsent(T item) {
        String identity = extractAndValidateIdentity(item);
        if (storage.containsKey(identity)) {
            log.warn("Skipped existing identity '{}' in addIfAbsent for {}", identity, type.getSimpleName());
            return false;
        }
        storage.put(identity, item);
        log.info("Added {} via addIfAbsent with identity '{}'", type.getSimpleName(), identity);
        return true;
    }

    public void addAll(Collection<T> items) {
        if (items == null) {
            log.error("Attempted to addAll from a null collection for {}", type.getSimpleName());
            throw new IllegalArgumentException("Items collection must not be null");
        }
        for (T item : items) {
            add(item);
        }
        log.info("Completed addAll of {} item(s) for {}", items.size(), type.getSimpleName());
    }

    public boolean removeByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            log.error("Invalid identity '{}' passed to removeByIdentity for {}", identity, type.getSimpleName());
            throw new IllegalArgumentException("Identity must not be null or blank");
        }
        T removed = storage.remove(identity);
        if (removed == null) {
            log.warn("Cannot remove {} with identity '{}': not found", type.getSimpleName(), identity);
            return false;
        }
        log.info("Removed {} with identity '{}'", type.getSimpleName(), identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            log.warn("Lookup requested with null or blank identity for {}", type.getSimpleName());
            return Optional.empty();
        }
        T found = storage.get(identity);
        if (found == null) {
            log.warn("{} with identity '{}' not found", type.getSimpleName(), identity);
            return Optional.empty();
        }
        log.info("Found {} with identity '{}'", type.getSimpleName(), identity);
        return Optional.of(found);
    }

    public List<T> findAll() {
        List<T> snapshot = List.copyOf(storage.values());
        log.info("Returned {} item(s) from findAll for {}", snapshot.size(), type.getSimpleName());
        return snapshot;
    }

    public List<T> findAllSorted(Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "Comparator must not be null");
        List<T> sorted = storage.values().stream()
                .sorted(comparator)
                .toList();
        log.info("Sorted {} item(s) for {} using custom comparator", sorted.size(), type.getSimpleName());
        return sorted;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Objects.requireNonNull(order, "SortOrder must not be null");
        Comparator<String> keyComparator = order == SortOrder.DESC
                ? Comparator.<String>naturalOrder().reversed()
                : Comparator.naturalOrder();

        List<T> sorted = storage.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(keyComparator))
                .map(Map.Entry::getValue)
                .toList();
        log.info("Sorted {} item(s) for {} by identity ({})", sorted.size(), type.getSimpleName(), order);
        return sorted;
    }

    public Stream<T> stream() {
        log.debug("Opened stream for {} with {} item(s)", type.getSimpleName(), storage.size());
        return storage.values().stream();
    }

    public int size() {
        return storage.size();
    }

    public Class<T> getType() {
        return type;
    }

    public IdentityExtractor<T> getExtractor() {
        return extractor;
    }

    private String extractAndValidateIdentity(T item) {
        if (item == null) {
            log.error("Attempted to insert null entity into {} repository", type.getSimpleName());
            throw new IllegalArgumentException("Item must not be null");
        }
        String identity = extractor.identityOf(item);
        if (identity == null || identity.isBlank()) {
            log.error("Entity of type {} has null or blank identity", type.getSimpleName());
            throw new IllegalArgumentException("Entity identity must not be null or blank");
        }
        return identity;
    }
}