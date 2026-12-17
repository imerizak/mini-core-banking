package com.imerizak.minicorebanking.usecase.account;

import com.imerizak.minicorebanking.domain.repository.AccountRepository;
import com.imerizak.minicorebanking.dto.result.AccountView;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GetAllAccountUseCase {

    private final AccountRepository accountRepository;

    public GetAllAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<AccountView> execute() {
        return accountRepository.findAll().stream()
                .map(AccountView::from)
                .toList();
    }
}
