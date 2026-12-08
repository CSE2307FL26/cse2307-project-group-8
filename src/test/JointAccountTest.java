package test;

import main.Bank;
import main.BankAccount;
import main.CheckingAccount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;

public class JointAccountTest {

    private Bank bank;
    private BankAccount account;

    @BeforeEach
    public void setUp() {
        bank = new Bank();
        account = new CheckingAccount(100);
        bank.addAccount(account);
        bank.createUsername("maria", account);
        bank.createPassword("maria", "password1");
    }

    @Test
    public void testJointOwnerCanLogInToSameAccount() {
        bank.addJointOwner("maria", "jordan", "password2");

        assertTrue(bank.login("jordan", "password2"));
        assertSame(account, bank.getAccount("jordan"));
    }

    @Test
    public void testBothOwnersSeeSameBalance() {
        bank.addJointOwner("maria", "jordan", "password2");

        bank.getAccount("maria").deposit(50);
        bank.getAccount("jordan").withdraw(20);

        assertEquals(30, bank.getAccount("maria").getBalance(), 0.001);
        assertEquals(30, bank.getAccount("jordan").getBalance(), 0.001);
    }

    @Test
    public void testGetOwnersAndIsJoint() {
        assertFalse(bank.isJointAccount(account));

        bank.addJointOwner("maria", "jordan", "password2");
        bank.addJointOwner("jordan", "priya", "password3");

        assertTrue(bank.isJointAccount(account));
        assertEquals(List.of("jordan", "maria", "priya"), bank.getOwners(account));
    }

    @Test
    public void testTakenUsernamesAreRejected() {
        BankAccount other = new BankAccount();
        bank.addAccount(other);
        bank.createUsername("marcus", other);
        bank.addAdmin("admin", "password5");

        assertThrows(IllegalArgumentException.class, () -> bank.addJointOwner("maria", "marcus", "password4"));
        assertThrows(IllegalArgumentException.class, () -> bank.addJointOwner("maria", "admin", "password6"));
        assertSame(other, bank.getAccount("marcus"));
    }

    @Test
    public void testInvalidInputsAreRejectedWithoutAddingOwner() {
        assertThrows(IllegalArgumentException.class, () -> bank.addJointOwner("maria", "jordan", "pass"));
        assertThrows(IllegalArgumentException.class, () -> bank.addJointOwner("maria", "  ", "password2"));
        assertThrows(IllegalArgumentException.class, () -> bank.addJointOwner("nobody", "jordan", "password2"));

        assertEquals(null, bank.getAccount("jordan"));
    }

    @Test
    public void testCannotAddOwnerToClosedAccount() {
        account.close();
        assertThrows(IllegalStateException.class, () -> bank.addJointOwner("maria", "jordan", "password2"));
    }
}