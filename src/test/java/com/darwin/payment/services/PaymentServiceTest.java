package com.darwin.payment.services;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentsResponseDTO;
import com.darwin.payment.controllers.dtos.response.ReversalPaymentResponseDTO;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private PaymentValidationStrategy paymentValidationStrategy;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        when(paymentValidationStrategy.getPaymentType())
                .thenReturn(PaymentType.ONE_TIME);

        paymentService = new PaymentService(
                transactionRepository,
                List.of(paymentValidationStrategy)
        );
    }

    @Test
    void shouldCreatePaymentSuccessfully() {
        CreatePaymentRequestDTO request = createPaymentRequest();

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.empty());

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreatePaymentResponseDTO response = paymentService.createPayment(request);

        ArgumentCaptor<Transaction> captor =
                ArgumentCaptor.forClass(Transaction.class);

        verify(transactionRepository).save(captor.capture());

        Transaction savedTransaction = captor.getValue();

        assertNotNull(response);
        assertEquals("123456", savedTransaction.getId());
        assertEquals(TransactionStatus.AUTHORIZED, savedTransaction.getStatus());
        assertEquals(new BigDecimal("150.00"), savedTransaction.getAmount());
        assertNotNull(savedTransaction.getNsu());
        assertNotNull(savedTransaction.getAuthorizationCode());

        verify(paymentValidationStrategy).validate(request);
    }

    @Test
    void shouldThrowExceptionWhenPaymentAlreadyExists() {
        CreatePaymentRequestDTO request = createPaymentRequest();

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.of(new Transaction()));

        assertThrows(
                PaymentAlreadyExistsException.class,
                () -> paymentService.createPayment(request)
        );

        verify(transactionRepository, never()).save(any());
        verify(paymentValidationStrategy, never()).validate(any());
    }

    @Test
    void shouldThrowExceptionWhenPaymentTypeIsNotSupported() {
        CreatePaymentRequestDTO request = createPaymentRequest();

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.empty());

        CreatePaymentRequestDTO.TransactionRequest transaction =
                request.getTransaction();

        transaction.getPaymentMethod().setType(PaymentType.MERCHANT_INSTALLMENTS);

        assertThrows(
                InvalidPaymentException.class,
                () -> paymentService.createPayment(request)
        );

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldReturnAllPaymentsWithoutStatusFilter() {
        Transaction transaction = createTransaction(
                "123456",
                TransactionStatus.AUTHORIZED
        );

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction));

        List<PaymentsResponseDTO> response =
                paymentService.getAllPayments(null);

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(transactionRepository).findAll();
        verify(transactionRepository, never()).findAllByStatus(any());
    }

    @Test
    void shouldReturnPaymentsFilteredByStatus() {
        Transaction transaction = createTransaction(
                "123456",
                TransactionStatus.AUTHORIZED
        );

        when(transactionRepository.findAllByStatus(TransactionStatus.AUTHORIZED))
                .thenReturn(List.of(transaction));

        List<PaymentsResponseDTO> response =
                paymentService.getAllPayments(TransactionStatus.AUTHORIZED);

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(transactionRepository)
                .findAllByStatus(TransactionStatus.AUTHORIZED);

        verify(transactionRepository, never()).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoPaymentsAreFound() {
        when(transactionRepository.findAll())
                .thenReturn(List.of());

        List<PaymentsResponseDTO> response =
                paymentService.getAllPayments(null);

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void shouldReturnPaymentById() {
        Transaction transaction = createTransaction(
                "123456",
                TransactionStatus.AUTHORIZED
        );

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.of(transaction));

        PaymentByIdResponseDTO response =
                paymentService.getPaymentById("123456");

        assertNotNull(response);

        verify(transactionRepository).findById("123456");
    }

    @Test
    void shouldThrowExceptionWhenPaymentDoesNotExist() {
        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.empty());

        assertThrows(
                PaymentNotFoundException.class,
                () -> paymentService.getPaymentById("123456")
        );
    }

    @Test
    void shouldReversePaymentSuccessfully() {
        Transaction transaction = createTransaction(
                "123456",
                TransactionStatus.AUTHORIZED
        );

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.of(transaction));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReversalPaymentResponseDTO response =
                paymentService.reversalPayment("123456");

        assertNotNull(response);
        assertEquals(TransactionStatus.CANCELED, transaction.getStatus());

        verify(transactionRepository).save(transaction);
    }

    @Test
    void shouldThrowExceptionWhenPaymentDoesNotExistForReversal() {
        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.empty());

        assertThrows(
                PaymentNotFoundException.class,
                () -> paymentService.reversalPayment("123456")
        );

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsAlreadyCanceled() {
        Transaction transaction = createTransaction(
                "123456",
                TransactionStatus.CANCELED
        );

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.of(transaction));

        assertThrows(
                InvalidReversalException.class,
                () -> paymentService.reversalPayment("123456")
        );

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsDenied() {
        Transaction transaction = createTransaction(
                "123456",
                TransactionStatus.DENIED
        );

        when(transactionRepository.findById("123456"))
                .thenReturn(Optional.of(transaction));

        assertThrows(
                InvalidReversalException.class,
                () -> paymentService.reversalPayment("123456")
        );

        verify(transactionRepository, never()).save(any());
    }

    private Transaction createTransaction(
            String id,
            TransactionStatus status
    ) {
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setType(PaymentType.ONE_TIME);
        paymentMethod.setInstallments(1);

        Transaction transaction = new Transaction();
        transaction.setId(id);
        transaction.setCard("123456******7890");
        transaction.setAmount(new BigDecimal("150.00"));
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setEstablishment("Loja Teste");
        transaction.setNsu("123456789012");
        transaction.setAuthorizationCode("ABC123");
        transaction.setStatus(status);
        transaction.setPaymentMethod(paymentMethod);

        return transaction;
    }

    private CreatePaymentRequestDTO createPaymentRequest() {
        CreatePaymentRequestDTO.PaymentMethodRequest paymentMethod =
                new CreatePaymentRequestDTO.PaymentMethodRequest();

        paymentMethod.setType(PaymentType.ONE_TIME);
        paymentMethod.setInstallments(1);

        CreatePaymentRequestDTO.TransactionDescriptionRequest description =
                new CreatePaymentRequestDTO.TransactionDescriptionRequest();

        description.setAmount(new BigDecimal("150.00"));
        description.setTransactionDate(LocalDateTime.now());
        description.setEstablishment("Loja Teste");

        CreatePaymentRequestDTO.TransactionRequest transaction =
                new CreatePaymentRequestDTO.TransactionRequest();

        transaction.setId("123456");
        transaction.setCard("123456******7890");
        transaction.setDescription(description);
        transaction.setPaymentMethod(paymentMethod);

        CreatePaymentRequestDTO request = new CreatePaymentRequestDTO();
        request.setTransaction(transaction);

        return request;
    }
}