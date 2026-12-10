package com.darwin.payment.configs;

import com.darwin.payment.models.enums.TransactionStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class TransactionStatusConverter implements Converter<String, TransactionStatus> {

    @Override
    public TransactionStatus convert(String source) {
        return TransactionStatus.fromValue(source);
    }
}