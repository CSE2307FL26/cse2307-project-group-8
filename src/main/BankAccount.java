package main;
import java.util.*;

public class BankAccount {

    protected double balance;
    private boolean closed;
    protected ArrayList<Transaction> transactionHistory;
    private double loanBalance;
    private HashMap<String, Double> foreignBalances = new HashMap<>();

    public BankAccount() {
        this.balance = 0;
        this.closed = false;
        this.transactionHistory = new ArrayList<Transaction>();
        this.loanBalance = 0;
    }

    public void deposit(double amount) {
        if(closed) {
            throw new IllegalStateException();
        }
        if(amount > 0) {
            this.balance += amount;
            transactionHistory.add(new Transaction("DEPOSIT", amount, null, this));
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
        Transaction transfer = new Transaction("TRANSFER", amount, this, destination);
        this.balance -= amount;
        this.transactionHistory.add(transfer);
        destination.balance += amount;
        destination.transactionHistory.add(transfer);
    }

    public void close() {
        if(balance != 0 || loanBalance != 0 || !foreignBalances.isEmpty()) {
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

    public ArrayList<Transaction> getTransactionHistory() {
        return this.transactionHistory;
    }

    public double withdraw(double withdrawValue){
        if (withdrawValue <= 0 || withdrawValue > this.balance) {
            throw new IllegalArgumentException("Invalid withdrawal amount");
        }
        this.balance -= withdrawValue;
        this.transactionHistory.add(new Transaction("WITHDRAWAL", withdrawValue, this, null));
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
        transactionHistory.add(new Transaction("LOAN", amount, null, this));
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
        transactionHistory.add(new Transaction("LOAN_PAYMENT", amount, this, null));

        return loanBalance;
    }

    public double getLoanBalance() {
        return loanBalance;
    }

    public void depositForeign(String currency, double amount) {
        if (closed) {
            throw new IllegalStateException("Account is closed");
        }
        if (!CurrencyConverter.isSupported(currency)) {
            throw new IllegalArgumentException("Unsupported currency");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        foreignBalances.merge(currency.toUpperCase(), amount, Double::sum);
    }

    public double getForeignBalance(String currency) {
        return foreignBalances.getOrDefault(currency.toUpperCase(), 0.0);
    }

    public Map<String, Double> getForeignBalances() {
        return new HashMap<>(foreignBalances);
    }

    public double getTotalBalanceInUsd() {
        double total = balance;
        for (Map.Entry<String, Double> entry : foreignBalances.entrySet()) {
            total += CurrencyConverter.toUsd(entry.getValue(), entry.getKey());
        }
        return total;
    }
}
