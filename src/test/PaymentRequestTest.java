package test;

import main.Bank;
import main.BankAccount;
import main.PaymentRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PaymentRequestTest {

    private Bank bank;
    private BankAccount alice;
    private BankAccount bob;

    @BeforeEach
    public void setUp() {
        bank = new Bank();
        alice = new BankAccount();
        bob = new BankAccount();
        bank.addAccount(alice);
        bank.addAccount(bob);
        bank.createUsername("alice", alice);
        bank.createUsername("bob", bob);
    }

    @Test
    public void testAcceptRequestTransfersMoney() {
        bob.deposit(100);
        PaymentRequest request = bank.sendPaymentRequest("alice", "bob", 40);

        assertEquals(1, bank.getPendingRequestsFor("bob").size());

        bank.acceptRequest(request);

        assertEquals(40, alice.getBalance(), 0.001);
        assertEquals(60, bob.getBalance(), 0.001);
        assertEquals(PaymentRequest.Status.ACCEPTED, request.getStatus());
        assertTrue(bank.getPendingRequestsFor("bob").isEmpty());
    }

    @Test
    public void testDeclineRequestMovesNoMoney() {
        bob.deposit(100);
        PaymentRequest request = bank.sendPaymentRequest("alice", "bob", 40);

        bank.declineRequest(request);

        assertEquals(0, alice.getBalance(), 0.001);
        assertEquals(100, bob.getBalance(), 0.001);
        assertEquals(PaymentRequest.Status.DECLINED, request.getStatus());
        assertTrue(bank.getPendingRequestsFor("bob").isEmpty());
    }

    @Test
    public void testAcceptWithInsufficientFundsStaysPending() {
        bob.deposit(10);
        PaymentRequest request = bank.sendPaymentRequest("alice", "bob", 40);

        assertThrows(IllegalStateException.class, () -> bank.acceptRequest(request));

        assertEquals(PaymentRequest.Status.PENDING, request.getStatus());
        assertEquals(0, alice.getBalance(), 0.001);
        assertEquals(10, bob.getBalance(), 0.001);
    }
}