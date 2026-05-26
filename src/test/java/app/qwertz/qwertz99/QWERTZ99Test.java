package app.qwertz.qwertz99;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Qwertz99Test {

    @Test
    void encodeDecodeRoundTripWithFallback() {
        Mappings mappings = Mappings.fallback();
        String plain = "Hello, World!";
        String encoded = Qwertz99.encode(plain, mappings);
        assertTrue(encoded.endsWith("99"));
        assertEquals(plain, Qwertz99.decode(encoded, mappings));
    }

    @Test
    void encodeKnownValue() {
        Mappings mappings = Mappings.fallback();
        assertEquals("10010110299", Qwertz99.encode("abc", mappings));
    }

    @Test
    void decodeRequiresTerminator() {
        Mappings mappings = Mappings.fallback();
        assertThrows(Qwertz99Exception.class, () -> Qwertz99.decode("100101102", mappings));
    }

    @Test
    void defaultQmapMatchesFallbackForLetters() {
        Mappings fallback = Mappings.fallback();
        Mappings loaded = Mappings.loadDefault();
        assertEquals(fallback.charWidth(), loaded.charWidth());
        assertEquals(fallback.supports98(), loaded.supports98());
        for (char character = 'a'; character <= 'z'; character++) {
            assertEquals(fallback.codeFor(character), loaded.codeFor(character));
        }
    }
}
