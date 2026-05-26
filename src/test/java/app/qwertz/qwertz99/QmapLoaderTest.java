package app.qwertz.qwertz99;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QmapLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void writeAndLoadRoundTrip() {
        Mappings original = Mappings.fallback();
        Path file = tempDir.resolve("test.qmap");
        QmapWriter.write(original, file);
        Mappings loaded = QmapLoader.load(file);
        assertEquals(original, loaded);
    }
}
