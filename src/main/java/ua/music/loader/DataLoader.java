package ua.music.loader;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.music.repository.DuplicateIdentityException;
import ua.music.repository.GenericRepository;
import ua.music.storage.FileStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class DataLoader<T> {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final FileStorage<T> storage;
    private final Validator validator;

    public DataLoader(FileStorage<T> storage) {
        this(storage, createDefaultValidator());
    }

    public DataLoader(FileStorage<T> storage, Validator validator) {
        this.storage = Objects.requireNonNull(storage, "FileStorage must not be null");
        this.validator = Objects.requireNonNull(validator, "Validator must not be null");
    }

    public LoadResult loadIntoRepository(Path file, GenericRepository<T> repository) {
        Objects.requireNonNull(file, "File path must not be null");
        Objects.requireNonNull(repository, "Repository must not be null");

        List<T> items;
        try {
            items = storage.load(file);
        } catch (IOException | RuntimeException ex) {
            log.error("Failed to read data file '{}': {}", file, ex.getMessage());
            RejectedRecord fileFailure = new RejectedRecord(
                    0,
                    "file",
                    "Failed to read file '" + file + "': " + ex.getMessage()
            );
            LoadResult result = new LoadResult(0, 0, List.of(fileFailure));
            logSummary(file, result);
            return result;
        }

        if (items == null) {
            items = List.of();
        }

        int readCount = items.size();
        int addedCount = 0;
        List<RejectedRecord> rejected = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            int recordNumber = i + 1;
            T item = items.get(i);

            if (item == null) {
                RejectedRecord nullRejection = new RejectedRecord(recordNumber, "record", "Record is null");
                rejected.add(nullRejection);
                log.warn("Rejected record #{} in '{}': field='{}', reason='{}'",
                        recordNumber, file, nullRejection.field(), nullRejection.reason());
                continue;
            }

            Set<ConstraintViolation<T>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                List<ConstraintViolation<T>> sorted = violations.stream()
                        .sorted(Comparator
                                .comparing((ConstraintViolation<T> v) -> v.getPropertyPath().toString())
                                .thenComparing(ConstraintViolation::getMessage))
                        .toList();

                for (ConstraintViolation<T> violation : sorted) {
                    String pathStr = violation.getPropertyPath().toString();
                    String field = pathStr.isEmpty() ? item.getClass().getSimpleName() : pathStr;
                    String message = violation.getMessage();
                    RejectedRecord rejection = new RejectedRecord(recordNumber, field, message);
                    rejected.add(rejection);
                    log.warn("Rejected record #{} in '{}': field='{}', reason='{}'",
                            recordNumber, file, field, message);
                }
                continue;
            }

            try {
                repository.add(item);
                addedCount++;
            } catch (DuplicateIdentityException ex) {
                RejectedRecord dupRejection = new RejectedRecord(
                        recordNumber,
                        "identity",
                        "Duplicate identity: " + ex.getMessage()
                );
                rejected.add(dupRejection);
                log.warn("Rejected duplicate record #{} in '{}': {}", recordNumber, file, ex.getMessage());
            } catch (RuntimeException ex) {
                RejectedRecord errRejection = new RejectedRecord(
                        recordNumber,
                        "repository",
                        ex.getMessage()
                );
                rejected.add(errRejection);
                log.warn("Rejected record #{} in '{}' during repository insert: {}",
                        recordNumber, file, ex.getMessage());
            }
        }

        LoadResult result = new LoadResult(readCount, addedCount, rejected);
        logSummary(file, result);
        return result;
    }

    private void logSummary(Path file, LoadResult result) {
        log.info("File '{}' summary: read={}, added={}, rejected={}",
                file, result.readCount(), result.addedCount(), result.rejectedCount());
    }

    private static Validator createDefaultValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        return factory.getValidator();
    }
}