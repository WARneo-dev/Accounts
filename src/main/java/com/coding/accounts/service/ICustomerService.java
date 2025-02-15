package com.coding.accounts.service;

import com.coding.accounts.dto.CustomerDetailsDto;

public interface ICustomerService {
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber, String correlationId);
}
