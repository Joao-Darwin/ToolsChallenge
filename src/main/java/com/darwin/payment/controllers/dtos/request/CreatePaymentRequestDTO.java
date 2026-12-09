package com.darwin.payment.controllers.dtos.request;

import com.darwin.payment.models.enums.PaymentType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CreatePaymentRequestDTO {

    @Valid
    @NotNull
    @JsonProperty("transacao")
    private TransactionRequest transaction;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class TransactionRequest {

        @NotBlank(message = "Cartão é obrigatório")
        @JsonProperty("cartao")
        private String card;

        @NotBlank(message = "ID é obrigatório")
        @JsonProperty("id")
        private String id;

        @Valid
        @NotNull
        @JsonProperty("descricao")
        private TransactionDescriptionRequest description;

        @Valid
        @NotNull
        @JsonProperty("formaPagamento")
        private PaymentMethodRequest paymentMethod;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class TransactionDescriptionRequest {

        @NotNull(message = "Valor da transação não pode ser null")
        @DecimalMin(value = "0.01", message = "Valor da transação deve ser maior que 0.00")
        @JsonProperty("valor")
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal amount;

        @NotNull(message = "Data da transação não pode ser null")
        @JsonProperty("dataHora")
        @JsonFormat(
                shape = JsonFormat.Shape.STRING,
                pattern = "dd/MM/yyyy HH:mm:ss"
        )
        private LocalDateTime transactionDate;

        @NotBlank(message = "Estabelecimento da transação não pode ser null")
        @JsonProperty("estabelecimento")
        private String establishment;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class PaymentMethodRequest {

        @NotNull(message = "Tipo do pagamento não pode ser null")
        @JsonProperty("tipo")
        private PaymentType type;

        @NotNull(message = "Quantidade de parcelas do pagamento não pode ser null")
        @Positive(message = "A quantidade de parcelas não pode ser menor que 1")
        @JsonProperty("parcelas")
        private Integer installments;
    }
}
