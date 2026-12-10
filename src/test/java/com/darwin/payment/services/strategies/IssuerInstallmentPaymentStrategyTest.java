package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.models.enums.PaymentType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IssuerInstallmentPaymentStrategyTest {

    private IssuerInstallmentPaymentStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new IssuerInstallmentPaymentStrategy();
    }

    @Test
    void shouldReturnIssuerInstallmentPaymentType() {
        assertEquals(
                PaymentType.ISSUER_INSTALLMENTS,
                strategy.getPaymentType()
        );
    }

    @Test
    void shouldValidatePaymentWithMultipleInstallments() {
        CreatePaymentRequestDTO request = createPaymentRequest(3);

        assertDoesNotThrow(() -> strategy.validate(request));
    }

    @Test
    void shouldThrowExceptionWhenInstallmentsIsOne() {
        CreatePaymentRequestDTO request = createPaymentRequest(1);

        InvalidPaymentException exception = assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );

        assertEquals(
                "Parcelamento no Emissor deve ter mais do que 1 parcela.",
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

        paymentMethod.setType(PaymentType.ISSUER_INSTALLMENTS);
        paymentMethod.setInstallments(installments);

        CreatePaymentRequestDTO.TransactionRequest transaction =
                new CreatePaymentRequestDTO.TransactionRequest();

        transaction.setPaymentMethod(paymentMethod);

        CreatePaymentRequestDTO request = new CreatePaymentRequestDTO();
        request.setTransaction(transaction);

        return request;
    }
}