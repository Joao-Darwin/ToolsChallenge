package com.darwin.payment.controllers.docs;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(
        name = "Payments",
        description = "Endpoints for payment operations"
)
public interface IPaymentController {

    @Operation(
            summary = "Create a payment",
            description = """
            Creates a new credit card payment.

            The payment method can be:
            - AVISTA: Single payment, with exactly one installment.
            - PARCELADO LOJA: Installment payment by the merchant.
            - PARCELADO EMISSOR: Installment payment by the card issuer.

            All valid payment requests are automatically authorized.
            The transaction ID must be unique.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Payment successfully created and authorized",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreatePaymentResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or payment validation error",
                    content = @Content(
                            mediaType = "application/json"
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A transaction with the provided ID already exists",
                    content = @Content(
                            mediaType = "application/json"
                    )
            )
    })
    ResponseEntity<CreatePaymentResponseDTO> createPayment(
            @Valid
            @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Payment information",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreatePaymentRequestDTO.class)
                    )
            )
            CreatePaymentRequestDTO requestDTO
    );
}
