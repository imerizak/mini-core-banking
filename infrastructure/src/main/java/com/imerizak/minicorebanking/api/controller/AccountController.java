package com.imerizak.minicorebanking.api.controller;

import com.imerizak.minicorebanking.api.dto.GetAccountResponse;
import com.imerizak.minicorebanking.api.dto.DepositRequest;
import com.imerizak.minicorebanking.api.dto.PostAccountResponse;
import com.imerizak.minicorebanking.api.dto.WithdrawelRequest;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.dto.command.OpenAccountCommand;
import com.imerizak.minicorebanking.dto.result.AccountView;
import com.imerizak.minicorebanking.usecase.account.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final GetAccountUseCase getAccountUseCase;
    private final OpenAccountUseCase openAccountUseCase;
    private final GetAllAccountUseCase getAllAccountUseCase;
    private final DepositOnAccountUseCase depositOnAccountUseCase;
    private final WithdrawelOnAccountUseCase withdrawOnAccountUseCase;

    public AccountController(GetAccountUseCase getAccountUseCase,
                             OpenAccountUseCase openAccountUseCase,
                             GetAllAccountUseCase getAllAccountUseCase,
                             DepositOnAccountUseCase depositOnAccountUseCase, WithdrawelOnAccountUseCase withdrawOnAccountUseCase) {
        this.getAccountUseCase = getAccountUseCase;
        this.openAccountUseCase = openAccountUseCase;
        this.getAllAccountUseCase = getAllAccountUseCase;
        this.depositOnAccountUseCase = depositOnAccountUseCase;
        this.withdrawOnAccountUseCase = withdrawOnAccountUseCase;
    }

    @GetMapping("/{id}")
    public GetAccountResponse getAccountById(@PathVariable UUID id) {
        return GetAccountResponse.from(getAccountUseCase.execute(new AccountId(id)));
    }

    @PostMapping
    public PostAccountResponse createAccount(@RequestBody OpenAccountCommand openAccountCommand) {
        AccountView accountView = openAccountUseCase.execute(openAccountCommand);
        return PostAccountResponse.from(accountView);
    }

    @GetMapping
    public List<GetAccountResponse> getAllAccounts() {
        return getAllAccountUseCase.execute().stream()
                .map(GetAccountResponse::from)
                .toList();
    }

    @PostMapping("/{id}/deposit")
    public GetAccountResponse deposit(@PathVariable UUID id,
                                      @RequestHeader("Idempotency-Key") String idempotencyKey,
                                      @RequestBody DepositRequest request) {
        return GetAccountResponse.from(depositOnAccountUseCase.execute(
                new AccountId(id), request.amount(), idempotencyKey));
    }

    @PostMapping("/{id}/withdraw")
    public GetAccountResponse withdraw(@PathVariable UUID id,
                                       @RequestHeader("Idempotency-Key") String idempotencyKey,
                                       @RequestBody WithdrawelRequest request) {
    return GetAccountResponse.from(withdrawOnAccountUseCase.execute(
             new AccountId(id), request.amount(), idempotencyKey));
    }

}
