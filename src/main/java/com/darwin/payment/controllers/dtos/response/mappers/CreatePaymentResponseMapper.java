package com.darwin.payment.controllers.dtos.response.mappers;

import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.models.Transaction;

public final class CreatePaymentResponseMapper {

    private CreatePaymentResponseMapper() {
    }

    public static CreatePaymentResponseDTO toResponse(Transaction transaction) {

        return CreatePaymentResponseDTO.builder()
                .transaction(
                        CreatePaymentResponseDTO.TransactionResponse.builder()
                                .card(transaction.getCard())
                                .id(transaction.getId())
                                .description(
                                        CreatePaymentResponseDTO.TransactionDescriptionResponse.builder()
                                                .amount(transaction.getAmount())
                                                .transactionDate(transaction.getTransactionDate())
                                                .establishment(transaction.getEstablishment())
                                                .nsu(transaction.getNsu())
                                                .authorizationCode(transaction.getAuthorizationCode())
                                                .status(transaction.getStatus())
                                                .build()
                                )
                                .paymentMethod(
                                        CreatePaymentResponseDTO.PaymentMethodResponse.builder()
                                                .type(transaction.getPaymentMethod().getType())
                                                .installments(transaction.getPaymentMethod().getInstallments())
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}