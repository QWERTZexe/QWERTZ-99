package app.qwertz.qwertz99;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Qwertz99ImageTest {

    @TempDir
    Path tempDir;

    @Test
    void imageRoundTrip() {
        Mappings mappings = Mappings.fallback();
        String encoded = Qwertz99.encode("test123", mappings);
        Path imagePath = tempDir.resolve("encoded.png");
        Qwertz99Image.encodeToImage(encoded, imagePath, new Random(42));
        String fromImage = Qwertz99Image.decodeFromImage(imagePath);
        assertEquals(encoded, fromImage);
    }
}
