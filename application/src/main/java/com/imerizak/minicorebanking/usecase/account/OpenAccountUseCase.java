package com.imerizak.minicorebanking.usecase.account;

import com.imerizak.minicorebanking.dto.command.OpenAccountCommand;
import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.Iban;
import com.imerizak.minicorebanking.domain.repository.AccountRepository;
import com.imerizak.minicorebanking.domain.repository.IbanGenerator;
import com.imerizak.minicorebanking.dto.result.AccountView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
public class OpenAccountUseCase {
    private final IbanGenerator ibanGenerator;
    private final AccountRepository accountRepository;
    private final Clock clock;

    public OpenAccountUseCase(IbanGenerator ibanGenerator, AccountRepository accountRepository, Clock clock) {
        this.ibanGenerator = ibanGenerator;
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    public AccountView execute(OpenAccountCommand openAccountCommand) {
        Iban iban = ibanGenerator.next();
        Account account = Account.open(iban, openAccountCommand.ownerName(), clock.instant());
        accountRepository.save(account);
        return AccountView.from(account);
    }
}
