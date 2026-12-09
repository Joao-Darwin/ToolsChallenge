package com.darwin.payment.models;

import com.darwin.payment.models.enums.TransactionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
public class Transaction {

    @Id
    @Column(name = "id", nullable = false, updatable = false, length = 50)
    private String id;

    @Column(name = "card", nullable = false, length = 30)
    private String card;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(name = "establishment", nullable = false, length = 150)
    private String establishment;

    @Column(name = "nsu", length = 20)
    private String nsu;

    @Column(name = "authorization_code", length = 20)
    private String authorizationCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransactionStatus status;

    @Embedded
    private PaymentMethod paymentMethod;
}
