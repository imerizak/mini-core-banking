package com.imerizak.minicorebanking.persistence.repository;

import com.imerizak.minicorebanking.persistence.entity.AccountWithdrawJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountWithdrawJpaRepository extends JpaRepository<AccountWithdrawJpaEntity, UUID> {

    Optional<AccountWithdrawJpaEntity> findByAccountIdAndIdempotencyKey(
            UUID accountId,
            String idempotencyKey);
}
