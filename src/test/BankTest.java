package test;

import main.BankAccount;
import main.Bank;
import main.CheckingAccount;
import main.SavingsAccount;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class BankTest {

    @Test
    public void testCreateAccount() {
        Bank testBank = new Bank();
        testBank.createAccount();
        testBank.createAccount();
        testBank.createAccount();
        assertEquals(testBank.getAccounts().size(), 3);
    }

    @Test
    public void testAccountInteraction() {
        Bank testBank = new Bank();
        testBank.createAccount();
        testBank.createAccount();
        assertEquals(testBank.getAccounts().size(), 2);

        BankAccount account1 = testBank.getAccounts().get(0);
        BankAccount account2 = testBank.getAccounts().get(1);
        account1.deposit(20);
        account1.transferTo(account2, 10);
        assertEquals(account1.getBalance(), 10, 0.01);
        assertEquals(account2.getBalance(), 10, 0.01);
    }

    @Test
    public void testCreateUsernameSuccess() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();
        bank.addAccount(account);

        assertTrue(bank.createUsername("sam123", account));
    }

    @Test
    public void testCreateUsernameAlreadyTaken() {
        Bank bank = new Bank();
        BankAccount first = new BankAccount();
        BankAccount second = new BankAccount();
        bank.addAccount(first);
        bank.addAccount(second);

        bank.createUsername("sam123", first);

        assertFalse(bank.createUsername("sam123", second));
    }

    @Test
    public void testCreateUsernameBlankThrows() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();
        bank.addAccount(account);

        assertThrows(IllegalArgumentException.class, () -> bank.createUsername("   ", account));
    }

    @Test
    public void testCreatePasswordSuccess() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();
        bank.addAccount(account);
        bank.createUsername("sam123", account);

        assertDoesNotThrow(() -> bank.createPassword("sam123", "securePass1"));
    }

    @Test
    public void testCreatePasswordWithoutUsernameThrows() {
        Bank bank = new Bank();

        assertThrows(IllegalArgumentException.class, () -> bank.createPassword("nobody", "securePass1"));
    }

    @Test
    public void testCreatePasswordTooShortThrows() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();
        bank.addAccount(account);
        bank.createUsername("sam123", account);

        assertThrows(IllegalArgumentException.class, () -> bank.createPassword("sam123", "short"));
    }

    @Test
    public void testGetAccountByUsername() {
        Bank testBank = new Bank();
        BankAccount account = new BankAccount();
        testBank.addAccount(account);
        testBank.createUsername("alice", account);

        assertTrue(testBank.getAccount("alice") == account);
        assertTrue(testBank.getAccount("nobody") == null);
    }

    @Test

    public void testAdminAccountCreation() {
        Bank bank = new Bank();
        bank.addAdmin("admin1", "password1");
        bank.addAdmin("admin2", "password2");
        assertThrows(IllegalArgumentException.class, () -> bank.addAdmin("admin1", "anotherPassword"));
        assertThrows(IllegalArgumentException.class, () -> bank.addAdmin("admin", "1234"));
        assertThrows(IllegalArgumentException.class, () -> bank.addAdmin(" ", "12345678"));

        assertTrue(bank.adminLogin("admin1", "password1"));
        assertTrue(bank.adminLogin("admin2", "password2"));
        assertFalse(bank.adminLogin("admin1", "12345678"));
        assertFalse(bank.adminLogin("hi", "67676767"));
    }

    @Test
    public void testAdminUsernameCannotBeUsedByCustomer() {
        Bank bank = new Bank();
        bank.addAdmin("admin", "password1");
        BankAccount account = new BankAccount();
        bank.addAccount(account);

        assertFalse(bank.createUsername("admin", account));
        assertTrue(bank.getAccount("admin") == null);
    }

    @Test
    public void testAdminCannotLogInAsCustomer() {
        Bank bank = new Bank();
        bank.addAdmin("admin", "password1");

        assertFalse(bank.login("admin", "password1"));
    }

    @Test
    public void testApplyInterestToAllOnlyAffectsSavings() {
        Bank bank = new Bank();
        SavingsAccount savings1 = new SavingsAccount(0.05);
        SavingsAccount savings2 = new SavingsAccount(0.10);
        CheckingAccount checking = new CheckingAccount(100);
        bank.addAccount(savings1);
        bank.addAccount(savings2);
        bank.addAccount(checking);
        savings1.deposit(100);
        savings2.deposit(200);
        checking.deposit(100);

        assertEquals(25, bank.applyInterestToAll(), 0.01);
        assertEquals(105, savings1.getBalance(), 0.01);
        assertEquals(220, savings2.getBalance(), 0.01);
        assertEquals(100, checking.getBalance(), 0.01);
    }
}
