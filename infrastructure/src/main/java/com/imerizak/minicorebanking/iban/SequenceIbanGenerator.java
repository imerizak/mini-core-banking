package com.imerizak.minicorebanking.iban;

import com.imerizak.minicorebanking.domain.model.Iban;
import com.imerizak.minicorebanking.domain.repository.IbanGenerator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SequenceIbanGenerator implements IbanGenerator {

    private final JdbcTemplate jdbcTemplate;

    public SequenceIbanGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public Iban next() {
        Long ibanSequence = jdbcTemplate.queryForObject("SELECT nextval('iban_sequence')", Long.class);
        Objects.requireNonNull(ibanSequence, "Failed to generate IBAN sequence");
        return Iban.fromSequence(ibanSequence);
    }
}
