package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.models.enums.PaymentType;
import org.springframework.stereotype.Component;

@Component
public class IssuerInstallmentPaymentStrategy implements PaymentValidationStrategy {

    @Override
    public PaymentType getPaymentType() {
        return PaymentType.ISSUER_INSTALLMENTS;
    }

    @Override
    public void validate(CreatePaymentRequestDTO request) {
        Integer installments = request.getTransaction()
                .getPaymentMethod()
                .getInstallments();

        if (installments <= 1) {
            throw new InvalidPaymentException(
                    "Parcelamento no Emissor deve ter mais do que 1 parcela."
            );
        }
    }
}