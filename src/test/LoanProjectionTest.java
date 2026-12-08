package test;

import main.LoanProjection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class LoanProjectionTest {

    @Test
    public void testMonthlyPaymentWithInterest() {
        LoanProjection projection = new LoanProjection(10000, 0.06, 12);
        assertEquals(860.66, projection.getMonthlyPayment(), 0.01);
    }

    @Test
    public void testMonthlyPaymentWithZeroInterest() {
        LoanProjection projection = new LoanProjection(1200, 0, 12);
        assertEquals(100, projection.getMonthlyPayment(), 0.001);
        assertEquals(0, projection.getTotalInterest(), 0.001);
    }

    @Test
    public void testTotalInterestAndTotalPaid() {
        LoanProjection projection = new LoanProjection(10000, 0.06, 12);
        assertEquals(10327.97, projection.getTotalPaid(), 0.01);
        assertEquals(327.97, projection.getTotalInterest(), 0.01);
    }

    @Test
    public void testHigherRateCostsMoreInterest() {
        LoanProjection low = new LoanProjection(5000, 0.03, 24);
        LoanProjection high = new LoanProjection(5000, 0.10, 24);
        assertTrue(high.getTotalInterest() > low.getTotalInterest());
    }

    @Test
    public void testRemainingBalanceDecreasesToZero() {
        LoanProjection projection = new LoanProjection(10000, 0.06, 36);
        assertEquals(10000, projection.getRemainingBalanceAfter(0), 0.001);
        double previous = 10000;
        for (int month = 1; month <= 36; month++) {
            double remaining = projection.getRemainingBalanceAfter(month);
            assertTrue(remaining < previous);
            previous = remaining;
        }
        assertEquals(0, projection.getRemainingBalanceAfter(36), 0.001);
    }

    @Test
    public void testRemainingBalanceWithZeroInterest() {
        LoanProjection projection = new LoanProjection(1200, 0, 12);
        assertEquals(600, projection.getRemainingBalanceAfter(6), 0.001);
    }

    @Test
    public void testBalanceIfUnpaidCompoundsMonthly() {
        LoanProjection projection = new LoanProjection(10000, 0.06, 12);
        assertEquals(10616.78, projection.getBalanceIfUnpaid(12), 0.01);
        assertEquals(10000, projection.getBalanceIfUnpaid(0), 0.001);
    }

    @Test
    public void testInvalidInputsThrow() {
        assertThrows(IllegalArgumentException.class, () -> new LoanProjection(0, 0.05, 12));
        assertThrows(IllegalArgumentException.class, () -> new LoanProjection(-100, 0.05, 12));
        assertThrows(IllegalArgumentException.class, () -> new LoanProjection(1000, -0.01, 12));
        assertThrows(IllegalArgumentException.class, () -> new LoanProjection(1000, 0.05, 0));
        assertThrows(IllegalArgumentException.class, () -> new LoanProjection(Double.NaN, 0.05, 12));
    }

    @Test
    public void testRemainingBalanceOutOfRangeThrows() {
        LoanProjection projection = new LoanProjection(1000, 0.05, 12);
        assertThrows(IllegalArgumentException.class, () -> projection.getRemainingBalanceAfter(-1));
        assertThrows(IllegalArgumentException.class, () -> projection.getRemainingBalanceAfter(13));
        assertThrows(IllegalArgumentException.class, () -> projection.getBalanceIfUnpaid(-1));
    }
}