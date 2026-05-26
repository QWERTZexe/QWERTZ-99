package app.qwertz.qwertz99;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class QmapGenerator {

    private QmapGenerator() {
    }

    public static Mappings generateRandom(Random random) {
        Map<Character, String> mappings = new LinkedHashMap<>();
        List<Integer> availableCodes = new ArrayList<>();
        for (int code = 100; code <= 998; code++) {
            availableCodes.add(code);
        }
        Collections.shuffle(availableCodes, random);

        int assigned = 0;
        for (int ordinal = 0; ordinal < 899 && !availableCodes.isEmpty(); ordinal++) {
            char character = (char) ordinal;
            if (isPrintableExcludingWhitespaceControls(character)) {
                mappings.put(character, String.valueOf(availableCodes.remove(availableCodes.size() - 1)));
                assigned++;
            }
        }

        if (assigned == 0) {
            throw new QWERTZ99Exception("Failed to generate random mapping");
        }

        return new Mappings(3, true, mappings);
    }

    public static Mappings generateRandom(Path outputPath, Random random) {
        Mappings mappings = generateRandom(random);
        QmapWriter.write(mappings, outputPath);
        return mappings;
    }

    private static boolean isPrintableExcludingWhitespaceControls(char character) {
        return Character.isDefined(character)
                && !Character.isISOControl(character)
                && character != '\r'
                && character != '\n'
                && character != '\t'
                && character != '\f'
                && character != '\u000b';
    }
}
