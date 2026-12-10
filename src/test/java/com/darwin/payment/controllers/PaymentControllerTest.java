package com.darwin.payment.controllers;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentsResponseDTO;
import com.darwin.payment.controllers.dtos.response.ReversalPaymentResponseDTO;
import com.darwin.payment.models.enums.TransactionStatus;
import com.darwin.payment.services.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    @Test
    void shouldCreatePaymentSuccessfully() {
        CreatePaymentRequestDTO request = mock(CreatePaymentRequestDTO.class);
        CreatePaymentResponseDTO expectedResponse = mock(CreatePaymentResponseDTO.class);

        when(paymentService.createPayment(request))
                .thenReturn(expectedResponse);

        ResponseEntity<CreatePaymentResponseDTO> response =
                paymentController.createPayment(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());

        verify(paymentService).createPayment(request);
    }

    @Test
    void shouldReturnAllPaymentsWithoutStatusFilter() {
        List<PaymentsResponseDTO> expectedResponse =
                List.of(mock(PaymentsResponseDTO.class));

        when(paymentService.getAllPayments(null))
                .thenReturn(expectedResponse);

        ResponseEntity<List<PaymentsResponseDTO>> response =
                paymentController.getAllPayments(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());

        verify(paymentService).getAllPayments(null);
    }

    @Test
    void shouldReturnPaymentsFilteredByStatus() {
        TransactionStatus status = TransactionStatus.AUTHORIZED;

        List<PaymentsResponseDTO> expectedResponse =
                List.of(mock(PaymentsResponseDTO.class));

        when(paymentService.getAllPayments(status))
                .thenReturn(expectedResponse);

        ResponseEntity<List<PaymentsResponseDTO>> response =
                paymentController.getAllPayments(status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());

        verify(paymentService).getAllPayments(status);
    }

    @Test
    void shouldReturnEmptyListWhenNoPaymentsAreFound() {
        when(paymentService.getAllPayments(null))
                .thenReturn(List.of());

        ResponseEntity<List<PaymentsResponseDTO>> response =
                paymentController.getAllPayments(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void shouldReturnPaymentById() {
        String id = "123456";

        PaymentByIdResponseDTO expectedResponse =
                mock(PaymentByIdResponseDTO.class);

        when(paymentService.getPaymentById(id))
                .thenReturn(expectedResponse);

        ResponseEntity<PaymentByIdResponseDTO> response =
                paymentController.getPaymentById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());

        verify(paymentService).getPaymentById(id);
    }

    @Test
    void shouldReversePaymentSuccessfully() {
        String id = "123456";

        ReversalPaymentResponseDTO expectedResponse =
                mock(ReversalPaymentResponseDTO.class);

        when(paymentService.reversalPayment(id))
                .thenReturn(expectedResponse);

        ResponseEntity<ReversalPaymentResponseDTO> response =
                paymentController.reversalPayment(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());

        verify(paymentService).reversalPayment(id);
    }
}