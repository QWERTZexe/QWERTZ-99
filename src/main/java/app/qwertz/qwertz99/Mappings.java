package app.qwertz.qwertz99;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Mappings {

    private final int charWidth;
    private final boolean supports98;
    private final Map<Character, String> charToCode;
    private final Map<String, Character> codeToChar;

    public Mappings(int charWidth, boolean supports98, Map<Character, String> charToCode) {
        if (charWidth <= 0) {
            throw new IllegalArgumentException("_char must be positive");
        }
        this.charWidth = charWidth;
        this.supports98 = supports98;
        this.charToCode = Collections.unmodifiableMap(new LinkedHashMap<>(charToCode));
        Map<String, Character> reverse = new LinkedHashMap<>();
        for (Map.Entry<Character, String> entry : this.charToCode.entrySet()) {
            reverse.putIfAbsent(entry.getValue(), entry.getKey());
        }
        this.codeToChar = Collections.unmodifiableMap(reverse);
    }

    public static Mappings fallback() {
        return FallbackMappings.create();
    }

    public static Mappings loadDefault() {
        return QmapLoader.loadClasspath("/default.qmap");
    }

    public int charWidth() {
        return charWidth;
    }

    public boolean supports98() {
        return supports98;
    }

    public Map<Character, String> charToCode() {
        return charToCode;
    }

    public String codeFor(char character) {
        String code = charToCode.get(character);
        if (code == null) {
            throw new QWERTZ99Exception("No mapping for character: " + character);
        }
        return code;
    }

    public Optional<Character> charFor(String code) {
        return Optional.ofNullable(codeToChar.get(code));
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Mappings other)) {
            return false;
        }
        return charWidth == other.charWidth
                && supports98 == other.supports98
                && charToCode.equals(other.charToCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(charWidth, supports98, charToCode);
    }
}
