package main;

import java.time.LocalDateTime;
import java.util.List;

public class Transaction {

    private String type;
    private double amount;
    private BankAccount from;
    private BankAccount to;
    private LocalDateTime timestamp;

    public Transaction(String type, double amount, BankAccount from, BankAccount to) {
        if (type == null || !List.of("DEPOSIT", "WITHDRAWAL", "TRANSFER", "INTEREST", "LOAN", "LOAN_PAYMENT").contains(type)) {
            throw new IllegalArgumentException("Invalid transaction type: " + type);
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive");
        }
        if (from == null && to == null) {
            throw new IllegalArgumentException("Transaction must involve at least one account");
        }
        this.type = type;
        this.amount = amount;
        this.from = from;
        this.to = to;
        this.timestamp = LocalDateTime.now();
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public BankAccount getFrom() {
        return from;
    }

    public BankAccount getTo() {
        return to;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public double getSignedAmount(BankAccount account) {
        if (account == to) {
            return amount;
        }
        if (account == from) {
            return -amount;
        }
        return 0;
    }

    @Override
    public String toString() {
        return timestamp + " " + type + " " + String.format("%.2f", amount);
    }
}
