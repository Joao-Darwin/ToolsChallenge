package com.darwin.payment.services.strategies;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.models.enums.PaymentType;

public interface PaymentValidationStrategy {

    PaymentType getPaymentType();

    void validate(CreatePaymentRequestDTO request);
}