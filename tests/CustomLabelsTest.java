package local.zhcommandhints;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;

public final class CustomLabelsTest {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("labels");
        Path file = dir.resolve("labels.tsv");
        Path export = dir.resolve("export.tsv");
        var labels = new CustomLabels(file);
        labels.put(null, "/set", "普通");
        String key = labels.put(null, "//set", "双斜杠");
        labels.exportTo(export);
        labels.remove("/" + key);
        if (!new CustomLabels(file).entries().equals(Map.of("set", "普通"))) throw new AssertionError();
        labels.importFrom(export);
        if (!labels.entries().equals(Map.of("set", "普通", "/set", "双斜杠"))) throw new AssertionError();
        try {
            labels.exportTo(export);
            throw new AssertionError("overwrote export");
        } catch (FileAlreadyExistsException expected) { }
        Files.writeString(export, "/set\tA\n/minecraft:set\tB\n");
        var before = labels.entries();
        try {
            labels.importFrom(export);
            throw new AssertionError("duplicate key accepted");
        } catch (IOException expected) {
            if (!before.equals(labels.entries()) || !before.equals(new CustomLabels(file).entries())) {
                throw new AssertionError("partial import");
            }
        }
        System.out.println("CustomLabelsTest passed");
    }
}
