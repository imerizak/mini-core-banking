package com.imerizak.minicorebanking.persistence.repository;

import com.imerizak.minicorebanking.persistence.entity.AccountDepositJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountDepositJpaRepository extends JpaRepository<AccountDepositJpaEntity, UUID> {
    Optional<AccountDepositJpaEntity> findByAccountIdAndIdempotencyKey(UUID accountId, String idempotencyKey);
}
