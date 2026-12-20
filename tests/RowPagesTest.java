package local.zhcommandhints;

public final class RowPagesTest {
    public static void main(String[] args) {
        int samples = 0;
        for (int size = 0; size <= 100; size++) {
            for (int capacity = 0; capacity <= 20; capacity++) {
                var pages = new RowPages(size, capacity);
                int count = capacity == 0 ? 0 : (size + capacity - 1) / capacity;
                int last = Math.max(0, count - 1) * capacity;
                if (pages.count() != count || pages.clamp(-1) != 0 || pages.clamp(size + 1) != last) {
                    throw new AssertionError(pages);
                }
                for (int offset = 0; offset <= last; offset++) {
                    int previous = 0;
                    int next = last;
                    for (int start = 0; start < last; start += capacity) {
                        if (start < offset) previous = start;
                        if (start > offset) {
                            next = start;
                            break;
                        }
                    }
                    if (pages.clamp(offset) != offset || pages.turn(offset, -1) != previous
                            || pages.turn(offset, 1) != next) {
                        throw new AssertionError(pages + " offset=" + offset);
                    }
                    samples++;
                }
            }
        }
        System.out.println("RowPagesTest passed: " + samples);
    }
}
