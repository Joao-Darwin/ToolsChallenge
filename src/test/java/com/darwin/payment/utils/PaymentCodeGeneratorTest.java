package com.darwin.payment.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentCodeGeneratorTest {

    @Test
    void shouldGenerateNsuWith12NumericCharacters() {
        String nsu = PaymentCodeGenerator.generateNsu();

        assertNotNull(nsu);
        assertEquals(12, nsu.length());
        assertTrue(nsu.matches("\\d{12}"));
    }

    @Test
    void shouldGenerateAuthorizationCodeWith6AlphanumericCharacters() {
        String authorizationCode =
                PaymentCodeGenerator.generateAuthorizationCode();

        assertNotNull(authorizationCode);
        assertEquals(6, authorizationCode.length());
        assertTrue(authorizationCode.matches("[A-Z0-9]{6}"));
    }

    @Test
    void shouldGenerateDifferentNsuValues() {
        String firstNsu = PaymentCodeGenerator.generateNsu();
        String secondNsu = PaymentCodeGenerator.generateNsu();

        assertNotEquals(firstNsu, secondNsu);
    }

    @Test
    void shouldGenerateDifferentAuthorizationCodes() {
        String firstCode = PaymentCodeGenerator.generateAuthorizationCode();
        String secondCode = PaymentCodeGenerator.generateAuthorizationCode();

        assertNotEquals(firstCode, secondCode);
    }
}