package app.qwertz.qwertz99;

import java.math.BigInteger;

/**
 * QWERTZ-98 password salting layered on top of QWERTZ-99 encoded strings.
 */
public final class QWERTZ98 {

    private QWERTZ98() {
    }

    public static String derivePassword(String password, Mappings mappings) {
        if (password == null) {
            throw new IllegalArgumentException("password must not be null");
        }
        StringBuilder concatenated = new StringBuilder();
        for (int i = 0; i < password.length(); i++) {
            concatenated.append(mappings.codeFor(password.charAt(i)));
        }
        BigInteger value = new BigInteger(concatenated.toString());
        for (int i = 0; i < password.length(); i++) {
            value = value.multiply(new BigInteger(mappings.codeFor(password.charAt(i))));
        }
        return QWERTZNumbers.intToStr(value);
    }

    public static String salt(String encodedWithTerminator, String password, Mappings mappings) {
        if (!QWERTZ99.isEncoded(encodedWithTerminator)) {
            throw new IllegalArgumentException("Input must end with 99 before salting");
        }
        String passwordValue = derivePassword(password, mappings);
        String body = encodedWithTerminator.substring(0, encodedWithTerminator.length() - QWERTZ99.TERMINATOR.length());
        BigInteger product = new BigInteger(body).multiply(new BigInteger(passwordValue));
        return QWERTZNumbers.intToStr(product) + QWERTZ99.SALT_SUFFIX;
    }

    public static String unsalt(String salted, String password, Mappings mappings) {
        if (!QWERTZ99.isSalted(salted)) {
            throw new IllegalArgumentException("Input must end with -98");
        }
        if (!mappings.supports98()) {
            throw new QWERTZ99Exception("Mapping does not support QWERTZ-98");
        }
        String passwordValue = derivePassword(password, mappings);
        String body = salted.substring(0, salted.length() - QWERTZ99.SALT_SUFFIX.length());
        BigInteger quotient = new BigInteger(body).divide(new BigInteger(passwordValue));
        return QWERTZNumbers.intToStr(quotient) + QWERTZ99.TERMINATOR;
    }
}
