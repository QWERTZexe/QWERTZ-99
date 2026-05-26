package app.qwertz.qwertz99;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QmapWriter {

    private QmapWriter() {
    }

    public static String format(Mappings mappings) {
        StringBuilder builder = new StringBuilder("[QMAP]");
        builder.append("{c:").append(mappings.charWidth()).append('}');
        builder.append("{s:").append(mappings.supports98() ? 1 : 0).append('}');
        for (Map.Entry<Character, String> entry : mappings.charToCode().entrySet()) {
            builder.append('(').append((int) entry.getKey()).append('|').append(entry.getValue()).append(')');
        }
        return builder.toString();
    }

    public static void write(Mappings mappings, Path path) {
        try {
            Files.writeString(path, format(mappings), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new QWERTZ99Exception("Error saving .qmap file: " + exception.getMessage());
        }
    }
}
