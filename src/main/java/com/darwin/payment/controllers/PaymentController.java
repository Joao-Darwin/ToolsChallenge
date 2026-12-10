package com.darwin.payment.controllers;

import com.darwin.payment.controllers.docs.IPaymentController;
import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentsResponseDTO;
import com.darwin.payment.controllers.dtos.response.ReversalPaymentResponseDTO;
import com.darwin.payment.models.enums.TransactionStatus;
import com.darwin.payment.services.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController implements IPaymentController {

    private final PaymentService paymentService;

    @Override
    @PostMapping
    public ResponseEntity<CreatePaymentResponseDTO> createPayment(
            @Valid @RequestBody CreatePaymentRequestDTO requestDTO) {

        CreatePaymentResponseDTO responseDTO = paymentService.createPayment(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @Override
    @GetMapping
    public ResponseEntity<List<PaymentsResponseDTO>> getAllPayments(@RequestParam(required = false) TransactionStatus status) {

        List<PaymentsResponseDTO> response = paymentService.getAllPayments(status);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<PaymentByIdResponseDTO> getPaymentById(@PathVariable String id) {

        PaymentByIdResponseDTO responseDTO = paymentService.getPaymentById(id);

        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @Override
    @PatchMapping("/{id}/reversal")
    public ResponseEntity<ReversalPaymentResponseDTO> reversalPayment(@PathVariable String id) {

        ReversalPaymentResponseDTO response = paymentService.reversalPayment(id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
