package com.darwin.payment.services;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentsResponseDTO;
import com.darwin.payment.controllers.dtos.response.ReversalPaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.mappers.CreatePaymentResponseMapper;
import com.darwin.payment.controllers.dtos.response.mappers.PaymentByIdResponseMapper;
import com.darwin.payment.controllers.dtos.response.mappers.PaymentsResponseMapper;
import com.darwin.payment.controllers.dtos.response.mappers.ReversalPaymentResponseMapper;
import com.darwin.payment.exception.exceptions.InvalidPaymentException;
import com.darwin.payment.exception.exceptions.InvalidReversalException;
import com.darwin.payment.exception.exceptions.PaymentAlreadyExistsException;
import com.darwin.payment.exception.exceptions.PaymentNotFoundException;
import com.darwin.payment.models.PaymentMethod;
import com.darwin.payment.models.Transaction;
import com.darwin.payment.models.enums.PaymentType;
import com.darwin.payment.models.enums.TransactionStatus;
import com.darwin.payment.repositories.TransactionRepository;
import com.darwin.payment.services.strategies.PaymentValidationStrategy;
import com.darwin.payment.utils.PaymentCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final TransactionRepository transactionRepository;
    private final Map<PaymentType, PaymentValidationStrategy> strategies;

    @Autowired
    public PaymentService(TransactionRepository transactionRepository, List<PaymentValidationStrategy> strategies) {
        this.transactionRepository = transactionRepository;
        this.strategies = strategies.stream()
                .collect(Collectors.toMap(
                        PaymentValidationStrategy::getPaymentType,
                        Function.identity()
                ));
    }

    public CreatePaymentResponseDTO createPayment(CreatePaymentRequestDTO requestDTO) {
        var transactionDTO = requestDTO.getTransaction();

        if (transactionRepository.findById(transactionDTO.getId()).isPresent()) {
            throw new PaymentAlreadyExistsException("Pagamento com ID já existente");
        }

        validatePayment(requestDTO);

        Transaction transaction = createTransaction(transactionDTO);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return CreatePaymentResponseMapper.toResponse(savedTransaction);
    }

    private void validatePayment(CreatePaymentRequestDTO requestDTO) {
        PaymentType paymentType = requestDTO.getTransaction()
                .getPaymentMethod()
                .getType();

        PaymentValidationStrategy strategy = strategies.get(paymentType);

        if (strategy == null) {
            throw new InvalidPaymentException("Pagamento não suportado");
        }

        strategy.validate(requestDTO);
    }

    private Transaction createTransaction(CreatePaymentRequestDTO.TransactionRequest transactionDTO) {

        PaymentMethod paymentMethod = new PaymentMethod();

        paymentMethod.setInstallments(transactionDTO.getPaymentMethod().getInstallments());
        paymentMethod.setType(transactionDTO.getPaymentMethod().getType());

        Transaction transaction = new Transaction();

        transaction.setId(transactionDTO.getId());
        transaction.setCard(transactionDTO.getCard());
        transaction.setAmount(transactionDTO.getDescription().getAmount());
        transaction.setTransactionDate(transactionDTO.getDescription().getTransactionDate());
        transaction.setEstablishment(transactionDTO.getDescription().getEstablishment());
        transaction.setNsu(PaymentCodeGenerator.generateNsu());
        transaction.setAuthorizationCode(PaymentCodeGenerator.generateAuthorizationCode());
        transaction.setStatus(TransactionStatus.AUTHORIZED);
        transaction.setPaymentMethod(paymentMethod);

        return transaction;
    }

    public List<PaymentsResponseDTO> getAllPayments(TransactionStatus status) {
        List<Transaction> transactions = status == null
                ? transactionRepository.findAll()
                : transactionRepository.findAllByStatus(status);

        return transactions.stream()
                .map(PaymentsResponseMapper::toResponse)
                .toList();
    }

    public PaymentByIdResponseDTO getPaymentById(String id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Pagamento não encontrado."
                ));

        return PaymentByIdResponseMapper.toResponse(transaction);
    }

    public ReversalPaymentResponseDTO reversalPayment(String id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Pagamento não encontrado."
                ));

        if (TransactionStatus.CANCELED == transaction.getStatus()) {
            throw new InvalidReversalException("Pagamento já estornado.");
        }

        if (TransactionStatus.DENIED == transaction.getStatus()) {
            throw new InvalidReversalException("Não é possível estornar um pagamento NEGADO.");
        }

        transaction.setStatus(TransactionStatus.CANCELED);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return ReversalPaymentResponseMapper.toResponse(savedTransaction);
    }
}
