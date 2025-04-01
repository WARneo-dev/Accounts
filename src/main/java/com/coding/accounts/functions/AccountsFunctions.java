package com.coding.accounts.functions;

import com.coding.accounts.service.IAccountsService;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.slf4j.Logger;

import java.util.function.Consumer;

@Configuration
public class AccountsFunctions {

    private static final Logger logger = LoggerFactory.getLogger(AccountsFunctions.class);
    /**
     * Creates a Consumer that updates the communication status for the given account number.
     * <p>
     * This consumer is intended to be used as a bean in a Spring Cloud Stream application.
     *
     * @param accountsService the service to use for updating the communication status
     * @return a Consumer that takes a Long representing an account number
     */
    @Bean
    public Consumer<Long> updateCommunication( IAccountsService accountsService){
        return accountNo ->{
            logger.info("Updating communication status for account {}", accountNo.toString() );
            accountsService.updateCommunicationStatus(accountNo);

        };
    }
}
