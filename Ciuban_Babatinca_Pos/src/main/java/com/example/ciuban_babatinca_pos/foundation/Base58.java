package com.example.ciuban_babatinca_pos.foundation;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Arrays;

public class Base58 {
    private static final char[] ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();
    private static final int BASE = ALPHABET.length;
    private static final SecureRandom RANDOM = new SecureRandom();


    private static final int[] INDEXES = new int[128];
    static {
        Arrays.fill(INDEXES, -1);
        for (int i = 0; i < ALPHABET.length; i++) {
            INDEXES[ALPHABET[i]] = i;
        }
    }


    public static String encode(byte[] input) {
        if (input.length == 0) return "";

        BigInteger num = new BigInteger(1, input);
        StringBuilder result = new StringBuilder();

        while (num.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divMod = num.divideAndRemainder(BigInteger.valueOf(BASE));
            num = divMod[0];
            result.insert(0, ALPHABET[divMod[1].intValue()]);
        }

        for (byte b : input) {
            if (b == 0) result.insert(0, ALPHABET[0]);
            else break;
        }

        return result.toString();
    }

    public static byte[] decode(String input) {
        if (input.isEmpty()) return new byte[0];

        BigInteger num = BigInteger.ZERO;
        for (char c : input.toCharArray()) {
            if (INDEXES[c] == -1) throw new IllegalArgumentException("Ungültiges Base58-Zeichen: " + c);
            num = num.multiply(BigInteger.valueOf(BASE)).add(BigInteger.valueOf(INDEXES[c]));
        }

        byte[] numBytes = num.toByteArray();
        int leadingZeros = 0;
        for (char c : input.toCharArray()) {
            if (c == ALPHABET[0]) leadingZeros++;
            else break;
        }

        byte[] output = new byte[numBytes.length - (numBytes[0] == 0 ? 1 : 0) + leadingZeros];
        System.arraycopy(numBytes, numBytes[0] == 0 ? 1 : 0, output, leadingZeros, output.length - leadingZeros);
        return output;
    }

    public static String randomString(int length) {
        byte[] randomBytes = new byte[length];
        RANDOM.nextBytes(randomBytes);
        return encode(randomBytes);
    }
}
