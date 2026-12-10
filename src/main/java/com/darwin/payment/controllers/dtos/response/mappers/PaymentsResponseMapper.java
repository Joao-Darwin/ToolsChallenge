package com.darwin.payment.controllers.dtos.response.mappers;

import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentsResponseDTO;
import com.darwin.payment.models.Transaction;

public final class PaymentsResponseMapper {

    private PaymentsResponseMapper() {
    }

    public static PaymentsResponseDTO toResponse(Transaction transaction) {

        return PaymentsResponseDTO.builder()
                .transaction(
                        PaymentsResponseDTO.TransactionResponse.builder()
                                .card(transaction.getCard())
                                .id(transaction.getId())
                                .description(
                                        PaymentsResponseDTO.TransactionDescriptionResponse.builder()
                                                .amount(transaction.getAmount())
                                                .transactionDate(transaction.getTransactionDate())
                                                .establishment(transaction.getEstablishment())
                                                .nsu(transaction.getNsu())
                                                .authorizationCode(transaction.getAuthorizationCode())
                                                .status(transaction.getStatus())
                                                .build()
                                )
                                .paymentMethod(
                                        PaymentsResponseDTO.PaymentMethodResponse.builder()
                                                .type(transaction.getPaymentMethod().getType())
                                                .installments(transaction.getPaymentMethod().getInstallments())
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}