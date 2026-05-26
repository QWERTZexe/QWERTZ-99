package app.qwertz.qwertz99;

/**
 * QWERTZ-99 text encoding: maps characters to numeric codes and terminates with {@code 99}.
 */
public final class QWERTZ99 {

    public static final String TERMINATOR = "99";
    public static final String SALT_SUFFIX = "-98";

    private QWERTZ99() {
    }

    public static String encode(String plainText, Mappings mappings) {
        if (plainText == null) {
            throw new IllegalArgumentException("plainText must not be null");
        }
        StringBuilder encoded = new StringBuilder();
        for (int i = 0; i < plainText.length(); i++) {
            encoded.append(mappings.codeFor(plainText.charAt(i)));
        }
        return encoded + TERMINATOR;
    }

    public static String decode(String encoded, Mappings mappings) {
        if (encoded == null) {
            throw new IllegalArgumentException("encoded must not be null");
        }
        if (!encoded.endsWith(TERMINATOR)) {
            throw new QWERTZ99Exception("Invalid string: missing 99 terminator");
        }
        String body = encoded.substring(0, encoded.length() - TERMINATOR.length());
        int width = mappings.charWidth();
        StringBuilder decoded = new StringBuilder();
        for (int index = 0; index < body.length(); index += width) {
            if (index + width > body.length()) {
                break;
            }
            String code = body.substring(index, index + width);
            mappings.charFor(code).ifPresent(character -> decoded.append(character));
        }
        return decoded.toString();
    }

    public static boolean isEncoded(String value) {
        return value != null && value.endsWith(TERMINATOR);
    }

    public static boolean isSalted(String value) {
        return value != null && value.endsWith(SALT_SUFFIX);
    }
}
