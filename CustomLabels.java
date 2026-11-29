package local.zhcommandhints;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

final class CustomLabels {
    static final int PATH_LIMIT = 256;
    static final int LABEL_LIMIT = 160;
    private static final int MAX_ENTRIES = 4096;
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final String HEADER = "# 指令汉语对照 v1 · 指令路径<Tab>中文";

    private final Path file;
    private Map<String, String> labels = Map.of();
    private IOException loadError;

    CustomLabels(Path file) {
        this.file = file;
        try {
            if (Files.exists(file)) labels = read(file);
        } catch (IOException e) {
            loadError = e;
        }
    }

    boolean loadFailed() { return loadError != null; }
    Map<String, String> entries() { return labels; }

    String lookup(String original, int start, String input) {
        if (labels.isEmpty() || original.isEmpty()) return null;
        if (start > 1 && !Character.isWhitespace(input.charAt(start - 1))) return null;
        String candidate = input.substring(0, start) + original;
        if (candidate.length() > PATH_LIMIT + 1) return null;
        return labels.get(normalize(candidate));
    }

    String put(String previous, String path, String label) throws IOException {
        TreeMap<String, String> updated = new TreeMap<>(labels);
        String key = checkedPath(path);
        if (previous != null && !previous.equals(key) && updated.containsKey(key)) {
            throw new IllegalArgumentException("该指令路径已存在");
        }
        if (previous != null) updated.remove(previous);
        updated.put(key, checkedLabel(label));
        save(updated);
        return key;
    }

    void remove(String path) throws IOException {
        TreeMap<String, String> updated = new TreeMap<>(labels);
        if (updated.remove(checkedPath(path)) != null) save(updated);
    }

    int importFrom(Path source) throws IOException {
        Map<String, String> incoming = read(source);
        TreeMap<String, String> updated = new TreeMap<>(labels);
        updated.putAll(incoming);
        if (!incoming.isEmpty()) save(updated);
        return incoming.size();
    }

    void exportTo(Path destination) throws IOException {
        if (loadError != null) throw loadError;
        if (Files.exists(destination)) throw new FileAlreadyExistsException(destination.toString());
        write(destination, labels, false);
    }

    private void save(Map<String, String> updated) throws IOException {
        if (loadError != null) throw loadError;
        if (updated.size() > MAX_ENTRIES) throw new IllegalArgumentException("对照条目上限为 " + MAX_ENTRIES + " 条");
        write(file, updated, true);
        labels = Collections.unmodifiableMap(updated);
    }

    private static Map<String, String> read(Path source) throws IOException {
        // Size check and bounded read also cover files modified while being opened.
        if (!Files.isRegularFile(source) || Files.size(source) > MAX_BYTES) throw new IOException("只支持不超过 4 MiB 的普通文件");
        byte[] data;
        try (var input = Files.newInputStream(source)) { data = input.readNBytes(MAX_BYTES + 1); }
        if (data.length > MAX_BYTES) throw new IOException("只支持不超过 4 MiB 的普通文件");
        String text = StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(data)).toString();
        if (text.startsWith("\ufeff")) text = text.substring(1);
        TreeMap<String, String> result = new TreeMap<>();
        int number = 0;
        for (String line : text.split("\\R")) {
            number++;
            if (line.isBlank() || line.stripLeading().startsWith("#")) continue;
            int tab = line.indexOf('\t');
            try {
                if (tab < 0) throw new IllegalArgumentException("请用一个制表符分隔指令路径和中文");
                String key = checkedPath(line.substring(0, tab));
                if (result.putIfAbsent(key, checkedLabel(line.substring(tab + 1))) != null) {
                    throw new IllegalArgumentException("指令路径重复");
                }
                if (result.size() > MAX_ENTRIES) throw new IllegalArgumentException("条目数量超限");
            } catch (IllegalArgumentException e) {
                throw new IOException("第 " + number + " 行：" + e.getMessage(), e);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    private static void write(Path path, Map<String, String> entries, boolean replace) throws IOException {
        Path target = path.toAbsolutePath();
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "zhcommandhints-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (var entry : entries.entrySet()) {
                    writer.write("/" + entry.getKey() + "\t" + entry.getValue());
                    writer.newLine();
                }
            }
            if (Files.size(temp) > MAX_BYTES) throw new IOException("对照文件超过 4 MiB");
            if (replace) {
                try { Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
                catch (AtomicMoveNotSupportedException e) { Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING); }
            } else {
                Files.move(temp, target);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static String checkedPath(String path) {
        String key = normalize(path);
        if (key.isEmpty() || key.length() > PATH_LIMIT || key.codePoints().anyMatch(Character::isISOControl)
                || !key.matches("/?[a-z0-9_.:-]+(?: .+)?")) {
            throw new IllegalArgumentException("请输入完整指令候选路径，例如 /gamemode creative");
        }
        return key;
    }

    private static String normalize(String path) {
        String normalized = path.strip();
        if (normalized.startsWith("/")) normalized = normalized.substring(1);
        normalized = normalized.replaceAll(" +", " ").toLowerCase(Locale.ROOT);
        if (normalized.startsWith("minecraft:")) normalized = normalized.substring("minecraft:".length());
        return normalized;
    }

    private static String checkedLabel(String label) {
        String text = label.strip();
        if (text.isEmpty() || text.length() > LABEL_LIMIT || label.codePoints().anyMatch(Character::isISOControl)
                || text.contains("\u2028") || text.contains("\u2029")) {
            throw new IllegalArgumentException("中文对照应为 1–160 字符的单行文本");
        }
        return text;
    }
}
