package com.imerizak.minicorebanking.persistence.mapper;

import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.model.Iban;
import com.imerizak.minicorebanking.domain.model.Money;
import com.imerizak.minicorebanking.persistence.entity.AccountJpaEntity;
import org.springframework.stereotype.Component;

import java.util.Currency;

@Component
public class AccountDomainEntityMapper {

    public AccountJpaEntity fromDomain(Account account) {
        return new AccountJpaEntity(
                account.id().value(),
                account.iban().value(),
                account.ownerName(),
                account.status(),
                account.balance().amount(),
                account.currency().getCurrencyCode(),
                account.version(),
                account.createdAt());
    }

    public Account toDomain(AccountJpaEntity accountJpaEntity) {
        return Account.reconstitute(
                new AccountId(accountJpaEntity.getId()),
                Iban.of(accountJpaEntity.getIban()),
                accountJpaEntity.getOwnerName(),
                accountJpaEntity.getStatus(),
                Money.of(accountJpaEntity.getBalance(), Currency.getInstance(accountJpaEntity.getCurrency())),
                accountJpaEntity.getVersion(),
                accountJpaEntity.getCreatedAt());
    }
}
