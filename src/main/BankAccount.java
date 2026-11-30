package main;
import java.util.*;

public class BankAccount {

    private double balance;
    private boolean closed;
    private ArrayList<Double> transactionHistory;
    private double loanBalance;

    public BankAccount() {
        this.balance = 0;
        this.closed = false;
        this.transactionHistory = new ArrayList<Double>();
        this.loanBalance = 0;
    }

    public void deposit(double amount) {
        if(closed) {
            throw new IllegalStateException();
        }
        if(amount > 0) {
            this.balance += amount;
            transactionHistory.add(amount);
        } else {
            throw new IllegalArgumentException();
        }
    }

    public void transferTo(BankAccount destination, double amount) {
        if(destination == this || amount <= 0) {
            throw new IllegalArgumentException();
        }
        if(amount > this.balance) {
            throw new IllegalStateException();
        }
        this.balance -= amount;
        this.transactionHistory.add(-amount);
        destination.transactionHistory.add(amount);
        destination.balance += amount;
    }

    public void close() {
        if(balance != 0 || loanBalance != 0) {
            throw new IllegalStateException();
        }
        this.closed = true;
    }

    public boolean isClosed() {
        return this.closed;
    }

    public double getBalance() {
        return this.balance;
    }

    public ArrayList<Double> getTransactionHistory() {
        return this.transactionHistory;
    }

    public double withdraw(double withdrawValue){
        if (withdrawValue <= 0 || withdrawValue > this.balance) {
            throw new IllegalArgumentException("Invalid withdrawal amount");
        }
        this.balance -= withdrawValue;
        this.transactionHistory.add(-withdrawValue);
        return this.balance;
    }

    public double checkBalanceOnAnyAccount(BankAccount account){
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }
        return account.getBalance();
    }

    public void takeLoan(double amount) {
        if (closed) {
            throw new IllegalStateException("Account is closed");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Loan amount must be positive and finite");
        }
        balance += amount;
        loanBalance += amount;
        transactionHistory.add(amount);
    }

    public double payLoan(double amount) {
        if (closed) {
            throw new IllegalStateException("Account is closed");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Payment must be positive and finite");
        }
        if (amount > loanBalance) {
            throw new IllegalArgumentException("Payment exceeds the outstanding loan");
        }
        if (amount > balance) {
            throw new IllegalStateException("Insufficient funds");
        }

        balance -= amount;
        loanBalance -= amount;
        transactionHistory.add(-amount);

        return loanBalance;
    }

    public double getLoanBalance() {
        return loanBalance;
    }

}