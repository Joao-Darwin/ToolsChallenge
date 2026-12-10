package com.darwin.payment.controllers.dtos.response;

import com.darwin.payment.models.enums.PaymentType;
import com.darwin.payment.models.enums.TransactionStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder
public class ReversalPaymentResponseDTO {

    @JsonProperty("transacao")
    private TransactionResponse transaction;

    @Getter
    @AllArgsConstructor
    @Builder
    public static class TransactionResponse {

        @JsonProperty("cartao")
        private String card;

        @JsonProperty("id")
        private String id;

        @JsonProperty("descricao")
        private TransactionDescriptionResponse description;

        @JsonProperty("formaPagamento")
        private PaymentMethodResponse paymentMethod;
    }

    @Getter
    @AllArgsConstructor
    @Builder
    public static class TransactionDescriptionResponse {

        @JsonProperty("valor")
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal amount;

        @JsonProperty("dataHora")
        @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "dd/MM/yyyy HH:mm:ss"
        )
        private LocalDateTime transactionDate;

        @JsonProperty("estabelecimento")
        private String establishment;

        @JsonProperty("nsu")
        private String nsu;

        @JsonProperty("codigoAutorizacao")
        private String authorizationCode;

        @JsonProperty("status")
        private TransactionStatus status;
    }

    @Getter
    @AllArgsConstructor
    @Builder
    public static class PaymentMethodResponse {

        @JsonProperty("tipo")
        private PaymentType type;

        @JsonProperty("parcelas")
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private Integer installments;
    }
}