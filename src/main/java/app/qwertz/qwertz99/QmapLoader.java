package app.qwertz.qwertz99;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class QmapLoader {

    private static final Pattern CHAR_WIDTH = Pattern.compile("\\{c:(\\d+)\\}");
    private static final Pattern SUPPORTS_98 = Pattern.compile("\\{s:([01])\\}");
    private static final Pattern PAIR = Pattern.compile("\\((\\d+)\\|(\\d+)\\)");

    private QmapLoader() {
    }

    public static Mappings load(Path path) {
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new QWERTZ99Exception("Error loading .qmap file: " + exception.getMessage());
        }
    }

    public static Mappings loadClasspath(String resourcePath) {
        String normalized = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        InputStream stream = QmapLoader.class.getResourceAsStream(normalized);
        if (stream == null) {
            throw new QWERTZ99Exception("Classpath resource not found: " + normalized);
        }
        try (stream) {
            return parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new QWERTZ99Exception("Error loading classpath .qmap: " + exception.getMessage());
        }
    }

    public static Mappings parse(String content) {
        String trimmed = content.strip();
        if (!trimmed.startsWith("[QMAP]")) {
            throw new QWERTZ99Exception("Invalid QMAP file format");
        }
        String body = trimmed.substring("[QMAP]".length());

        Matcher charMatcher = CHAR_WIDTH.matcher(body);
        Matcher supportMatcher = SUPPORTS_98.matcher(body);
        if (!charMatcher.find() || !supportMatcher.find()) {
            throw new QWERTZ99Exception("Missing _char or _supports98 specification");
        }

        int charWidth = Integer.parseInt(charMatcher.group(1));
        boolean supports98 = Integer.parseInt(supportMatcher.group(1)) == 1;

        Map<Character, String> mappings = new LinkedHashMap<>();
        Matcher pairMatcher = PAIR.matcher(body);
        while (pairMatcher.find()) {
            char character = (char) Integer.parseInt(pairMatcher.group(1));
            mappings.put(character, pairMatcher.group(2));
        }

        return new Mappings(charWidth, supports98, mappings);
    }
}
