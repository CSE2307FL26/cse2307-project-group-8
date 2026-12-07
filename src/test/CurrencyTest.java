package test;

import main.BankAccount;
import main.CurrencyConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class CurrencyTest {

    @Test
    public void testConvertToUsd() {
        assertEquals(108.27, CurrencyConverter.toUsd(100, "EUR"), 0.001);
    }

    @Test
    public void testForeignDepositIsSeparateFromDollarBalance() {
        BankAccount account = new BankAccount();
        account.deposit(50);
        account.depositForeign("EUR", 100);

        assertEquals(50, account.getBalance(), 0.001);
        assertEquals(100, account.getForeignBalance("EUR"), 0.001);
        assertEquals(158.27, account.getTotalBalanceInUsd(), 0.001);
    }

    @Test
    public void testUnsupportedCurrencyThrows() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class, () -> account.depositForeign("XYZ", 10));
        assertEquals(0, account.getForeignBalance("XYZ"), 0.001);
    }
}