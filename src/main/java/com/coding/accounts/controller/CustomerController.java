package com.coding.accounts.controller;

import com.coding.accounts.dto.CustomerDetailsDto;
import com.coding.accounts.dto.CustomerDto;
import com.coding.accounts.dto.ErrorResponseDto;
import com.coding.accounts.service.ICustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "REST APIs for Customers in Bank",
        description = "REST APIs in codingBank to fetch customer details"
)
@RestController
@RequestMapping(path = "/api/v1/",produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    private final ICustomerService iCustomerService;

    public CustomerController(ICustomerService iCustomerService){
        this.iCustomerService = iCustomerService;
    }

    /**
     * REST API to fetch customer details based on mobile number
     *
     * @param correlationId the correlation id of the request
     * @param mobileNumber the mobile number of the customer to find
     * @return a ResponseEntity containing the customer details dto
     */
    @Operation(summary = "Get customer details",
            description = "Get customer details based on mobile number"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer details retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @GetMapping("fetchCustomerDetails")
    public ResponseEntity<CustomerDetailsDto> fetchCustomerDetails(
            @RequestHeader("coding-bank-correlation-id") String correlationId,
            @RequestParam @Pattern(regexp = "^\\d{10}$"
                    , message = "Mobile number should be 10 digits") String mobileNumber) {

        // Log the correlation id to be used for tracing the request
        logger.debug("coding-bank-correlation-id is found in header: {}", correlationId);

        // Fetch the customer details from the service
        CustomerDetailsDto customerDetailsDto = iCustomerService.fetchCustomerDetails(mobileNumber,correlationId);

        // Return the customer details in the response
        return ResponseEntity.status(HttpStatus.OK).body(customerDetailsDto);
    }
}
