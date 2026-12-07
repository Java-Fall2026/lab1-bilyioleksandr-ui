package ua.music.loader;

import java.util.List;

public record RejectedRecord(
        int recordNumber,
        String field,
        String reason
) {
}