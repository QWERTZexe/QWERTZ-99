package app.qwertz.qwertz99;

import java.math.BigInteger;

final class QWERTZNumbers {

    private QWERTZNumbers() {
    }

    static String intToStr(BigInteger n) {
        if (n.equals(BigInteger.ZERO)) {
            return "0";
        }
        boolean negative = n.signum() < 0;
        BigInteger value = n.abs();
        StringBuilder digits = new StringBuilder();
        while (!value.equals(BigInteger.ZERO)) {
            BigInteger[] divRem = value.divideAndRemainder(BigInteger.TEN);
            digits.append(divRem[1]);
            value = divRem[0];
        }
        String result = digits.reverse().toString();
        return negative ? "-" + result : result;
    }
}
