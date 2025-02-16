package com.coding.accounts.service.impl;

import com.coding.accounts.dto.*;
import com.coding.accounts.entity.Accounts;
import com.coding.accounts.entity.Customer;
import com.coding.accounts.exception.ResourceNotFoundException;
import com.coding.accounts.mapper.AccountsMapper;
import com.coding.accounts.mapper.CustomerMapper;
import com.coding.accounts.repository.AccountsRepository;
import com.coding.accounts.repository.CustomerRepository;
import com.coding.accounts.service.ICustomerService;
import com.coding.accounts.service.client.CardsFeignClient;
import com.coding.accounts.service.client.LoansFeignClient;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomerServiceImpl implements ICustomerService {

    private AccountsRepository accountsRepository;

    private CustomerRepository customerRepository;

    private CardsFeignClient cardsFeignClient;

    private LoansFeignClient loansFeignClient;

    @Override
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber, String correlationId) {

        // Find the customer by mobile number
        Customer customer = customerRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));

        // Find the account which belongs to the customer
        Accounts accounts = accountsRepository.findByCustomerId(customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Accounts", "customerId", customer.getId().toString()));


        CustomerDetailsDto customerDetailsDto = CustomerMapper.mapToCustomerDetailsDto(customer,new CustomerDetailsDto());

        customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(accounts,new AccountsDto()));

        ResponseEntity<LoansDto> loansDtoResponseEntity = loansFeignClient.fetchLoanDetails(correlationId, mobileNumber);
        if(null!=loansDtoResponseEntity) {
            customerDetailsDto.setLoansDto(loansDtoResponseEntity.getBody());
        }

        ResponseEntity<CardsDto> cardsDtoResponseEntity = cardsFeignClient.fetchCardDetails(correlationId, mobileNumber);
        if(null!=cardsDtoResponseEntity) {
            customerDetailsDto.setCardsDto(cardsDtoResponseEntity.getBody());
        }

        // Return the populated customerDetailsDto
        return customerDetailsDto;
    }
}
