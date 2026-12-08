package main;

public class LoanProjection {

    public static final double USUAL_RATE = 0.05;

    private final double loanAmount;
    private final double yearlyRate;
    private final int months;

    public LoanProjection(double loanAmount, double yearlyRate, int months) {
        if (!Double.isFinite(loanAmount) || loanAmount <= 0) {
            throw new IllegalArgumentException("Please enter an amount greater than 0.");
        }
        if (!Double.isFinite(yearlyRate) || yearlyRate < 0) {
            throw new IllegalArgumentException("The interest rate can't be negative.");
        }
        if (months <= 0) {
            throw new IllegalArgumentException("The loan needs to last at least 1 month.");
        }
        this.loanAmount = loanAmount;
        this.yearlyRate = yearlyRate;
        this.months = months;
    }

    public double getLoanAmount() {
        return loanAmount;
    }

    public double getYearlyRate() {
        return yearlyRate;
    }

    public int getMonths() {
        return months;
    }

    private double getMonthlyRate() {
        return yearlyRate / 12;
    }

    //the same payment every month that pays the loan off right on time
    public double getMonthlyPayment() {
        double rate = getMonthlyRate();
        if (rate == 0) {
            return loanAmount / months;
        }
        return loanAmount * rate / (1 - Math.pow(1 + rate, -months));
    }

    public double getTotalPaid() {
        return getMonthlyPayment() * months;
    }

    public double getTotalInterest() {
        return getTotalPaid() - loanAmount;
    }

    //how much is still owed after paying for this many months
    public double getRemainingBalanceAfter(int monthsPaid) {
        if (monthsPaid < 0 || monthsPaid > months) {
            throw new IllegalArgumentException("Pick a month between 0 and " + months + ".");
        }
        if (monthsPaid == months) {
            return 0;
        }
        double rate = getMonthlyRate();
        if (rate == 0) {
            return loanAmount - getMonthlyPayment() * monthsPaid;
        }
        double growth = Math.pow(1 + rate, monthsPaid);
        return loanAmount * growth - getMonthlyPayment() * (growth - 1) / rate;
    }

    //how much would be owed if nothing was ever paid back
    public double getBalanceIfUnpaid(int monthsPassed) {
        if (monthsPassed < 0) {
            throw new IllegalArgumentException("Months can't be negative.");
        }
        return loanAmount * Math.pow(1 + getMonthlyRate(), monthsPassed);
    }
}