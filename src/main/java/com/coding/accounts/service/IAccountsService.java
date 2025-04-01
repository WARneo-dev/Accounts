package com.coding.accounts.service;

import com.coding.accounts.dto.CustomerDto;

public interface IAccountsService {

    /**
     * Create a new account in the system.
     *
     * @param customerDto a new {@link CustomerDto} object which contains the customer's details
     */
    void createAccount(CustomerDto customerDto);

    /**
     * Gets the account details of a customer from the system.
     *
     * @param mobileNumber the mobile number of the customer to find
     * @return a {@link CustomerDto} object containing the customer's details
     */
    CustomerDto getAccountsDetails(String mobileNumber);

    boolean updateAccount(CustomerDto customerDto);

    /**
     * Deletes the account associated with the given mobile number.
     * <p>
     * If the account is not found, a ResourceNotFoundException is thrown.
     *
     * @param mobileNumber the mobile number of the account to delete
     * @return true if the account was successfully deleted, false otherwise
     */
    boolean deleteAccount(String mobileNumber);

    /**
     * Updates the communication status for a given account number.
     *
     * @param accountNo the account number to update the communication status for
     * @return true if the communication status update was successful, false otherwise
     */
    boolean updateCommunicationStatus(Long accountNo);
}
