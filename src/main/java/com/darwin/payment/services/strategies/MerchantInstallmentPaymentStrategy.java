package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.models.enums.PaymentType;
import org.springframework.stereotype.Component;

@Component
public class MerchantInstallmentPaymentStrategy implements PaymentValidationStrategy {

    @Override
    public PaymentType getPaymentType() {
        return PaymentType.MERCHANT_INSTALLMENTS;
    }

    @Override
    public void validate(CreatePaymentRequestDTO paymentRequestDTO) {

        Integer installments = paymentRequestDTO.getTransaction().getPaymentMethod().getInstallments();

        if (installments <= 1) {
            throw new InvalidPaymentException(
                    "Parcelamento na Loja deve ter mais do que 1 parcela."
            );
        }

        String establishment = paymentRequestDTO.getTransaction().getDescription().getEstablishment();

        if (establishment == null || establishment.isBlank()) {
            throw new InvalidPaymentException(
                    "Parcelamento na Loja deve conter um estabelecimento."
            );
        }
    }
}