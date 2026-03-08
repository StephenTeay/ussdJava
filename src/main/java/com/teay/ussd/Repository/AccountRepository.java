package com.teay.ussd.Repository;

import com.teay.ussd.Models.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public interface AccountRepository extends JpaRepository<Account,String> {
}
