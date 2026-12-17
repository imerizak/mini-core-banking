package com.imerizak.minicorebanking.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferTests {

    private static final Instant NOW = Instant.now();
    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Iban IBAN = Iban.of("FR7699999000010000000000115");

    @Test
    void completesTransferWithBalancedLedgerEntries() {
        Account source = account("100.00");
        Account destination = account("0.00");
        Transfer transfer = Transfer.create("transfer-1", source, destination, money("25.25"), NOW);

        List<LedgerEntry> entries = transfer.execute(source, destination, NOW);

        assertEquals(TransferStatus.COMPLETED, transfer.status());
        assertEquals(money("74.75"), source.balance());
        assertEquals(money("25.25"), destination.balance());
        assertEquals(2, entries.size());
        assertEquals(entries.get(0).transactionId(), entries.get(1).transactionId());
        assertEquals(Direction.DEBIT, entries.get(0).direction());
        assertEquals(Direction.CREDIT, entries.get(1).direction());
        assertEquals(entries.get(0).amount(), entries.get(1).amount());
        assertEquals(source.balance(), entries.get(0).balanceAfter());
        assertEquals(destination.balance(), entries.get(1).balanceAfter());
        assertThrows(IllegalStateException.class, () -> transfer.execute(source, destination, NOW));
        assertEquals(money("74.75"), source.balance());
        assertEquals(money("25.25"), destination.balance());
    }

    @Test
    void rejectsTransferToSameAccountWithoutWritingEntries() {
        Account account = account("100.00");
        Transfer transfer = Transfer.create("transfer-self", account, account, money("1.00"), NOW);

        List<LedgerEntry> entries = transfer.execute(account, account, NOW);

        assertEquals(TransferStatus.REJECTED, transfer.status());
        assertFalse(transfer.reason().isBlank());
        assertEquals(List.of(), entries);
        assertEquals(money("100.00"), account.balance());
    }

    @Test
    void rejectsFrozenDestinationWithoutDebitingSource() {
        Account source = account("100.00");
        Account destination = account("0.00");
        destination.freeze();
        Transfer transfer = Transfer.create("transfer-frozen", source, destination, money("10.00"), NOW);

        assertEquals(List.of(), transfer.execute(source, destination, NOW));

        assertEquals(TransferStatus.REJECTED, transfer.status());
        assertEquals(money("100.00"), source.balance());
        assertEquals(money("0.00"), destination.balance());
    }

    @Test
    void rejectsInsufficientFundsWithoutChangingBalances() {
        Account source = account("5.00");
        Account destination = account("0.00");
        Transfer transfer = Transfer.create("transfer-overdraft", source, destination, money("5.01"), NOW);

        assertEquals(List.of(), transfer.execute(source, destination, NOW));

        assertEquals(TransferStatus.REJECTED, transfer.status());
        assertEquals(money("5.00"), source.balance());
        assertEquals(money("0.00"), destination.balance());
    }

    @Test
    void rejectsAmountsWithMoreThanTwoDecimalPlaces() {
        assertThrows(IllegalArgumentException.class, () -> money("1.001"));
        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                "transfer-zero", account("1.00"), account("0.00"), money("0.00"), NOW));
    }

    private static Account account(String balance) {
        return Account.reconstitute(
                AccountId.generate(), IBAN, "Test owner", AccountStatus.OPEN,
                money(balance), 0L, NOW);
    }

    private static Money money(String amount) {
        return Money.of(new BigDecimal(amount), EUR);
    }
}
