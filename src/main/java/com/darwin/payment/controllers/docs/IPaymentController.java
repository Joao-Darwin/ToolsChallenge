package com.darwin.payment.controllers.docs;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import org.springframework.http.ResponseEntity;

public interface IPaymentController {

    ResponseEntity<CreatePaymentResponseDTO> createPayment(CreatePaymentRequestDTO requestDTO);
}
