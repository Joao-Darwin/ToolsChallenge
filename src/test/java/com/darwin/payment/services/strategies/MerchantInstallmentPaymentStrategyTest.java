package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.models.enums.PaymentType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MerchantInstallmentPaymentStrategyTest {

    private MerchantInstallmentPaymentStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new MerchantInstallmentPaymentStrategy();
    }

    @Test
    void shouldReturnMerchantInstallmentPaymentType() {
        assertEquals(
                PaymentType.MERCHANT_INSTALLMENTS,
                strategy.getPaymentType()
        );
    }

    @Test
    void shouldValidatePaymentSuccessfully() {
        CreatePaymentRequestDTO request = createPaymentRequest(
                3,
                "Loja Teste"
        );

        assertDoesNotThrow(() -> strategy.validate(request));
    }

    @Test
    void shouldThrowExceptionWhenInstallmentsIsOne() {
        CreatePaymentRequestDTO request = createPaymentRequest(
                1,
                "Loja Teste"
        );

        InvalidPaymentException exception = assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );

        assertEquals(
                "Parcelamento na Loja deve ter mais do que 1 parcela.",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenInstallmentsIsZero() {
        CreatePaymentRequestDTO request = createPaymentRequest(
                0,
                "Loja Teste"
        );

        assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenEstablishmentIsNull() {
        CreatePaymentRequestDTO request = createPaymentRequest(
                3,
                null
        );

        InvalidPaymentException exception = assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );

        assertEquals(
                "Parcelamento na Loja deve conter um estabelecimento.",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenEstablishmentIsBlank() {
        CreatePaymentRequestDTO request = createPaymentRequest(
                3,
                "   "
        );

        InvalidPaymentException exception = assertThrows(
                InvalidPaymentException.class,
                () -> strategy.validate(request)
        );

        assertEquals(
                "Parcelamento na Loja deve conter um estabelecimento.",
                exception.getMessage()
        );
    }

    private CreatePaymentRequestDTO createPaymentRequest(
            Integer installments,
            String establishment
    ) {
        CreatePaymentRequestDTO.PaymentMethodRequest paymentMethod =
                new CreatePaymentRequestDTO.PaymentMethodRequest();

        paymentMethod.setType(PaymentType.MERCHANT_INSTALLMENTS);
        paymentMethod.setInstallments(installments);

        CreatePaymentRequestDTO.TransactionDescriptionRequest description =
                new CreatePaymentRequestDTO.TransactionDescriptionRequest();

        description.setEstablishment(establishment);

        CreatePaymentRequestDTO.TransactionRequest transaction =
                new CreatePaymentRequestDTO.TransactionRequest();

        transaction.setPaymentMethod(paymentMethod);
        transaction.setDescription(description);

        CreatePaymentRequestDTO request = new CreatePaymentRequestDTO();
        request.setTransaction(transaction);

        return request;
    }
}