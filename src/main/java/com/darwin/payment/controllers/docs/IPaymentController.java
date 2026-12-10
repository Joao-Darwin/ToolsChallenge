package com.darwin.payment.controllers.docs;

import com.darwin.payment.controllers.dtos.request.CreatePaymentRequestDTO;
import com.darwin.payment.controllers.dtos.response.CreatePaymentResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentByIdResponseDTO;
import com.darwin.payment.controllers.dtos.response.PaymentsResponseDTO;
import com.darwin.payment.controllers.dtos.response.ReversalPaymentResponseDTO;
import com.darwin.payment.exception.exceptions.InvalidReversalException;
import com.darwin.payment.exception.exceptions.PaymentNotFoundException;
import com.darwin.payment.models.enums.TransactionStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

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

    @Operation(
            summary = "Get all payments",
            description = """
        Retrieves all payment transactions.

        An optional status filter can be provided to retrieve
        transactions with a specific status.

        Available statuses:
        - AUTHORIZED: Authorized payments.
        - DENIED: Denied payments.
        - CANCELED: Canceled payments.

        If no status is provided, all transactions are returned.
        """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Payments successfully retrieved",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = PaymentsResponseDTO.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid status filter",
                    content = @Content(
                            mediaType = "application/json"
                    )
            )
    })
    ResponseEntity<List<PaymentsResponseDTO>> getAllPayments(
            @Parameter(
                    description = "Optional filter to retrieve payments by transaction status",
                    example = "AUTHORIZED",
                    schema = @Schema(implementation = TransactionStatus.class)
            )
            @RequestParam(required = false)
            TransactionStatus status
    );

    @Operation(
            summary = "Get payment by ID",
            description = """
        Retrieves a payment transaction using its unique identifier.

        Returns the complete payment information, including:
        - Card information.
        - Transaction details.
        - Payment method.
        - NSU and authorization code.
        - Transaction status.
        """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Payment successfully retrieved",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PaymentByIdResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Payment transaction not found",
                    content = @Content(
                            mediaType = "application/json"
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid transaction ID",
                    content = @Content(
                            mediaType = "application/json"
                    )
            )
    })
    ResponseEntity<PaymentByIdResponseDTO> getPaymentById(
            @Parameter(
                    description = "Unique identifier of the payment transaction",
                    example = "123",
                    required = true
            )
            @PathVariable("id") String id
    );

    @Operation(
            summary = "Estornar pagamento",
            description = "Realiza o estorno de um pagamento previamente autorizado, alterando seu status para CANCELADO."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pagamento estornado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReversalPaymentResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Não foi possível realizar o estorno. O pagamento já foi cancelado ou possui um status que não permite o estorno.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = InvalidReversalException.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pagamento não encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PaymentNotFoundException.class)
                    )
            )
    })
    ResponseEntity<ReversalPaymentResponseDTO> reversalPayment(
            @Parameter(
                    description = "Identificador único do pagamento",
                    example = "123456",
                    required = true
            )
            @PathVariable String id
    );
}
