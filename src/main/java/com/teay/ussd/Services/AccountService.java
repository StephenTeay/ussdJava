package com.teay.ussd.Services;

import com.teay.ussd.Exceptions.InvalidPinException;
import com.teay.ussd.Models.Account;
import com.teay.ussd.Repository.AccountRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accountRepository, BCryptPasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String withdraw(String phoneNumber, BigDecimal amount, String pin) throws InvalidPinException {
        Account account = accountRepository.findById(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if(account.getHashedPin().equals(passwordEncoder.encode(pin))) {

            if (account.getBalance().compareTo(amount) < 0) {
                return "END Insufficient funds";
            }

            account.setBalance(account.getBalance().subtract(amount));
            accountRepository.save(account);

            return "END Withdrawal successful. New balance: " + account.getBalance();
        }
        throw new InvalidPinException("invalid pin");
    }


    public String createAccount(String phoneNumber, String pin){
        Optional<Account> account = accountRepository.findById(phoneNumber);
        if(account.isPresent()){
            throw new RuntimeException("Account already exist");
        }
        Account newAccount = new Account(phoneNumber,passwordEncoder.encode(pin),BigDecimal.ZERO);
        accountRepository.save(newAccount);
        return "END Account created successfully";
    }

    @Transactional
    public String deposit(String phoneNumber, BigDecimal amount){
        Account account = accountRepository.findById(phoneNumber).orElseThrow(()->new RuntimeException("Account doesn't exist"));
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        return "END Account credited with: "+amount;
    }

    public BigDecimal checkBalance(String phoneNumber, String pin) throws InvalidPinException {
        Account account = accountRepository.findById(phoneNumber).orElseThrow(()-> new RuntimeException("Account doesn't exist"));
        if(account.getHashedPin().equals(passwordEncoder.encode(pin))) {
            return account.getBalance();
        }
        throw new InvalidPinException("Invalid Pin");
    }
}
