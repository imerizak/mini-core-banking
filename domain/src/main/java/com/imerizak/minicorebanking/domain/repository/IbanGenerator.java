package com.imerizak.minicorebanking.domain.repository;

import com.imerizak.minicorebanking.domain.model.Iban;

public interface IbanGenerator {

    Iban next();
}
