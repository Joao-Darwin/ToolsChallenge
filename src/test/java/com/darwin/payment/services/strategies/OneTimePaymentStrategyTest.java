package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.models.enums.PaymentType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OneTimePaymentStrategyTest {

    private OneTimePaymentStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new OneTimePaymentStrategy();
    }

    @Test
    void shouldReturnOneTimePaymentType() {
        assertEquals(
                PaymentType.ONE_TIME,
                strategy.getPaymentType()
        );
    }

    @Test
    void shouldValidatePaymentSuccessfully() {
        CreatePaymentRequestDTO request = createPaymentRequest(1);

        assertDoesNotThrow(() -> strategy.validate(request));
    }

    @Test
    void shouldThrowExceptionWhenInstallmentsIsGreaterThanOne() {
        CreatePaymentRequestDTO request = createPaymentRequest(2);

        InvalidPaymentException exception = assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );

        assertEquals(
                "Pagamentos feitos a vista devem ter exatamente 1 parcela.",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenInstallmentsIsZero() {
        CreatePaymentRequestDTO request = createPaymentRequest(0);

        assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );
    }

    private CreatePaymentRequestDTO createPaymentRequest(Integer installments) {
        CreatePaymentRequestDTO.PaymentMethodRequest paymentMethod =
                new CreatePaymentRequestDTO.PaymentMethodRequest();

        paymentMethod.setType(PaymentType.ONE_TIME);
        paymentMethod.setInstallments(installments);

        CreatePaymentRequestDTO.TransactionRequest transaction =
                new CreatePaymentRequestDTO.TransactionRequest();

        transaction.setPaymentMethod(paymentMethod);

        CreatePaymentRequestDTO request = new CreatePaymentRequestDTO();
        request.setTransaction(transaction);

        return request;
    }
}