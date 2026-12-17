package com.imerizak.minicorebanking.usecase.account;

import com.imerizak.minicorebanking.domain.exception.AccountNotFoundException;
import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.repository.AccountRepository;
import com.imerizak.minicorebanking.dto.result.AccountView;
import org.springframework.stereotype.Service;

@Service
public class GetAccountUseCase {

    private final AccountRepository accountRepository;

    public GetAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountView execute(AccountId accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        return AccountView.from(account);
    }
}
