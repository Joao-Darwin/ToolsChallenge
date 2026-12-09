package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.models.enums.PaymentType;
import org.springframework.stereotype.Component;

@Component
public class OneTimePaymentStrategy implements PaymentValidationStrategy {

    @Override
    public PaymentType getPaymentType() {
        return PaymentType.ONE_TIME;
    }

    @Override
    public void validate(CreatePaymentRequestDTO paymentRequestDTO) {

        Integer installments = paymentRequestDTO.getTransaction().getPaymentMethod().getInstallments();

        if (installments != 1) {
            throw new InvalidPaymentException(
                    "Pagamentos feitos a vista devem ter exatamente 1 parcela."
            );
        }
    }
}