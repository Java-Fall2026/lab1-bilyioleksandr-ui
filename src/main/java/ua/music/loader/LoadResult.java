package ua.music.loader;

import java.util.List;

public record LoadResult(
        int readCount,
        int addedCount,
        List<RejectedRecord> rejected
) {
    public LoadResult {
        rejected = rejected == null ? List.of() : List.copyOf(rejected);
    }

    public int rejectedCount() {
        return rejected.size();
    }
}