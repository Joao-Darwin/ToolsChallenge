package com.darwin.payment.controllers.dtos.response.mappers;

import com.darwin.payment.controllers.dtos.response.ReversalPaymentResponseDTO;
import com.darwin.payment.models.Transaction;

public final class ReversalPaymentResponseMapper {

    private ReversalPaymentResponseMapper() {
    }

    public static ReversalPaymentResponseDTO toResponse(Transaction transaction) {

        return ReversalPaymentResponseDTO.builder()
                .transaction(
                        ReversalPaymentResponseDTO.TransactionResponse.builder()
                                .card(transaction.getCard())
                                .id(transaction.getId())
                                .description(
                                        ReversalPaymentResponseDTO.TransactionDescriptionResponse.builder()
                                                .amount(transaction.getAmount())
                                                .transactionDate(transaction.getTransactionDate())
                                                .establishment(transaction.getEstablishment())
                                                .nsu(transaction.getNsu())
                                                .authorizationCode(transaction.getAuthorizationCode())
                                                .status(transaction.getStatus())
                                                .build()
                                )
                                .paymentMethod(
                                        ReversalPaymentResponseDTO.PaymentMethodResponse.builder()
                                                .type(transaction.getPaymentMethod().getType())
                                                .installments(transaction.getPaymentMethod().getInstallments())
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}