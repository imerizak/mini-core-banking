package com.imerizak.minicorebanking.domain.model;

import java.math.BigInteger;
import java.util.Objects;

public record Iban(String value) {

    private static final String BANK_CODE = "99999";     // fictif
    private static final String BRANCH_CODE = "00001";   // fictif
    private static final long MAX_ACCOUNT_NUMBER = 99_999_999_999L;  // 11 chiffres

    public Iban {
        Objects.requireNonNull(value, "iban");
        if (!value.matches("FR\\d{2}[0-9A-Z]{23}") || mod97(value.substring(4) + value.substring(0, 4)) != 1) {
            throw new IllegalArgumentException("IBAN invalide : " + value);
        }
    }

    public static Iban of(String value) {
        return new Iban(value);
    }

    public static Iban fromSequence(long sequence) {
        if (sequence < 0 || sequence > MAX_ACCOUNT_NUMBER) {
            throw new IllegalArgumentException("Séquence hors limites : " + sequence);
        }

        String accountNumber = String.format("%011d", sequence);

        long ribKey = 97 - ((89 * Long.parseLong(BANK_CODE)
                + 15 * Long.parseLong(BRANCH_CODE)
                + 3 * Long.parseLong(accountNumber)) % 97);

        String bban = BANK_CODE + BRANCH_CODE + accountNumber + String.format("%02d", ribKey);

        int checkKey = 98 - mod97(bban + "FR00");

        return new Iban("FR" + String.format("%02d", checkKey) + bban);
    }

    private static int mod97(String s) {
        StringBuilder digits = new StringBuilder();
        for (char c : s.toCharArray()) {
            digits.append(Character.getNumericValue(c));
        }
        return new BigInteger(digits.toString()).mod(BigInteger.valueOf(97)).intValue();
    }
}