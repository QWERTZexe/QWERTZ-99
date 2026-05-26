package app.qwertz.qwertz99;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Qwertz98Test {

    @Test
    void saltAndUnsaltRoundTrip() {
        Mappings mappings = Mappings.fallback();
        String password = "key";
        String encoded = Qwertz99.encode("secret", mappings);
        String salted = Qwertz98.salt(encoded, password, mappings);
        String restored = Qwertz98.unsalt(salted, password, mappings);
        assertEquals(encoded, restored);
        assertEquals("secret", Qwertz99.decode(restored, mappings));
    }

    @Test
    void derivePasswordIsDeterministic() {
        Mappings mappings = Mappings.fallback();
        assertEquals(Qwertz98.derivePassword("ab", mappings), Qwertz98.derivePassword("ab", mappings));
    }
}
