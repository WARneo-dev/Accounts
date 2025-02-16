package com.coding.accounts.controller;


import com.coding.accounts.constants.AccountsConstants;
import com.coding.accounts.dto.AccountsContactInfoDto;
import com.coding.accounts.dto.CustomerDto;
import com.coding.accounts.dto.ErrorResponseDto;
import com.coding.accounts.dto.ResponseDto;
import com.coding.accounts.service.IAccountsService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeoutException;


@Tag(
    name = "CRUD REST APIs for Accounts in Bank",
    description = "CRUD REST APIs for Accounts in Bank to CREATE,UPDATE,DELETE and GET accounts details"
)
@RestController
@RequestMapping(path = "/api/v1/accounts",produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class AccountsController {

    private static final Logger logger = LoggerFactory.getLogger(AccountsController.class);

    private final IAccountsService accountsService;

    @Value("${build.version}")
    private String buildVersion;

    private final AccountsContactInfoDto accountsContactInfoDto;

    private final Environment environment;

    public AccountsController(IAccountsService accountsService, com.coding.accounts.dto.AccountsContactInfoDto accountsContactInfoDto, Environment environment){
        this.accountsService = accountsService;
        this.accountsContactInfoDto = accountsContactInfoDto;
        this.environment = environment;
    }

    @Operation(summary = "Create a new account",
            description = "Create a new account in the system"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @PostMapping("/create")
    public ResponseEntity<ResponseDto>  createAccount(@Valid @RequestBody CustomerDto customerDto) {
        accountsService.createAccount(customerDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ResponseDto(AccountsConstants.STATUS_201,AccountsConstants
                .MESSAGE_201));
    }

    @Operation(summary = "Get account details",
            description = "Get account details from the system"
    )
    @ApiResponses({
            @ApiResponse (responseCode = "200", description = "Account details retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @GetMapping("/details")
    public ResponseEntity<CustomerDto> getAccountsDetails(@RequestParam @Pattern(regexp = "^\\d{10}$"
            , message = "Mobile number should be 10 digits") String mobileNumber) {
        CustomerDto customerDto = accountsService.getAccountsDetails(mobileNumber);
        return ResponseEntity.ok(customerDto);
    }


    @Operation(summary = "Update account details",
            description = "Update account details in the system"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account details updated successfully"),
            @ApiResponse(responseCode = "417", description = "Update operation failed. Please try again."),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })

    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateAccountDetails(@Valid @RequestBody CustomerDto customerDto) {
        boolean isUpdated = accountsService.updateAccount(customerDto);
        if (isUpdated) {
            return ResponseEntity.ok(new ResponseDto(AccountsConstants.STATUS_200,AccountsConstants.MESSAGE_200));
        }else{
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ResponseDto(AccountsConstants.STATUS_417,AccountsConstants.MESSAGE_417_UPDATE));
        }
    }

    @Operation(summary = "Delete account details",
            description = "Delete account details from the system"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account details deleted successfully"),
            @ApiResponse(responseCode = "417", description = "Delete operation failed. Please try again"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteAccountsDetails(@RequestParam @Pattern(regexp = "^\\d{10}$"
            , message = "Mobile number should be 10 digits") String mobileNumber) {
        boolean isUpdated = accountsService.deleteAccount(mobileNumber);
        if (isUpdated) {
            return ResponseEntity.ok(new ResponseDto(AccountsConstants.STATUS_200,AccountsConstants.MESSAGE_200));
        }else{
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ResponseDto(AccountsConstants.STATUS_417,AccountsConstants.MESSAGE_417_DELETE));
        }
    }


    @Operation(summary = "Get account build version details",
            description = "Get account build version details from the system"
    )
    @ApiResponses({
            @ApiResponse (responseCode = "200", description = "Account build version details retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @Retry(name = "getAccountVersion",fallbackMethod = "getAccountVersionFallback")
    @GetMapping("/version")
    public ResponseEntity<String> getAccountVersion() throws TimeoutException {
        logger.debug("getAccountVersion method invoked");
//        throw new NullPointerException("Null pointer exception");
        throw new TimeoutException();
//        return ResponseEntity.ok(buildVersion);
    }

    public ResponseEntity<String> getAccountVersionFallback(Throwable t) {
        logger.debug("getAccountVersionFallback method invoked");
        return ResponseEntity.ok("9.0");
    }


    @Operation(summary = "Get account java version details",
            description = "Get account java version details from the system"
    )
    @ApiResponses({
            @ApiResponse (responseCode = "200", description = "Account java version details retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @RateLimiter(name = "getJavaVersion",fallbackMethod = "getJavaVersionFallback")
    @GetMapping("/java-version")
    public ResponseEntity<String> getJavaVersion() {
        return ResponseEntity.ok(environment.getProperty("JAVA_HOME"));
    }

    public ResponseEntity<String> getJavaVersionFallback(Throwable t) {
        return ResponseEntity.ok("java 8");
    }

    @Operation(summary = "Get account contact info details",
            description = "Get account contact info details from the system"
    )
    @ApiResponses({
            @ApiResponse (responseCode = "200", description = "Account contact info details retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error.",content = @Content(
                    schema = @Schema(implementation = ErrorResponseDto.class)
            ))
    })
    @GetMapping("/contact-info")
    public ResponseEntity<AccountsContactInfoDto> getContactInfo() {

        return ResponseEntity.ok(accountsContactInfoDto);
    }
}
