package com.darwin.payment.models.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentType {

    ONE_TIME("AVISTA"),
    MERCHANT_INSTALLMENTS("PARCELADO LOJA"),
    ISSUER_INSTALLMENTS("PARCELADO EMISSOR");

    private final String value;

    PaymentType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static PaymentType fromValue(String value) {

        for (PaymentType type : values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }

        throw new IllegalArgumentException(
                "Invalid payment type: " + value
        );
    }
}