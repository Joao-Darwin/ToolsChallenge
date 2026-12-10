package com.darwin.payment.controllers.dtos.response.mappers;

import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.models.Transaction;

public final class PaymentByIdResponseMapper {

    private PaymentByIdResponseMapper() {
    }

    public static PaymentByIdResponseDTO toResponse(Transaction transaction) {

        return PaymentByIdResponseDTO.builder()
                .transaction(
                        PaymentByIdResponseDTO.TransactionResponse.builder()
                                .card(transaction.getCard())
                                .id(transaction.getId())
                                .description(
                                        PaymentByIdResponseDTO.TransactionDescriptionResponse.builder()
                                                .amount(transaction.getAmount())
                                                .transactionDate(transaction.getTransactionDate())
                                                .establishment(transaction.getEstablishment())
                                                .nsu(transaction.getNsu())
                                                .authorizationCode(transaction.getAuthorizationCode())
                                                .status(transaction.getStatus())
                                                .build()
                                )
                                .paymentMethod(
                                        PaymentByIdResponseDTO.PaymentMethodResponse.builder()
                                                .type(transaction.getPaymentMethod().getType())
                                                .installments(transaction.getPaymentMethod().getInstallments())
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}