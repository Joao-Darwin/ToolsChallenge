package com.darwin.payment.utils;

import java.security.SecureRandom;

public final class PaymentCodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int NSU_LENGTH = 12;
    private static final int AUTHORIZATION_CODE_LENGTH = 6;

    private PaymentCodeGenerator() {}

    public static String generateNsu() {
        return generateNumericCode(NSU_LENGTH);
    }

    public static String generateAuthorizationCode() {
        return generateAlphanumericCode(AUTHORIZATION_CODE_LENGTH);
    }

    private static String generateNumericCode(int length) {
        StringBuilder code = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            code.append(RANDOM.nextInt(10));
        }

        return code.toString();
    }

    private static String generateAlphanumericCode(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            code.append(characters.charAt(
                    RANDOM.nextInt(characters.length())
            ));
        }

        return code.toString();
    }
}