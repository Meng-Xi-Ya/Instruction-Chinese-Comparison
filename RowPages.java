package local.zhcommandhints;

/** Counts visible tree rows, including group headings and synthetic parents. */
record RowPages(int size, int capacity) {
    int count() {
        return capacity == 0 || size == 0 ? 0 : (size - 1) / capacity + 1;
    }

    int clamp(int offset) {
        int lastStart = Math.max(0, count() - 1) * capacity;
        return Math.max(0, Math.min(offset, lastStart));
    }

    int turn(int offset, int direction) {
        if (capacity == 0) return 0;
        int start = offset / capacity * capacity;
        // After line scrolling, Previous first returns to the current page's start.
        if (direction < 0 && offset != start) return start;
        return clamp(start + direction * capacity);
    }
}
