package main;

import java.util.*;

public class MainMenu {

    private static final int START_OPTIONS = 3;
    private static final int ACCOUNT_OPTIONS = 15;
    private static final double CHECKING_OVERDRAFT_LIMIT = 100;
    private static final double SAVINGS_INTEREST_RATE = 0.02;

    private Bank bank;
    private BankAccount userAccount;
    private String currentUsername;
    private Scanner keyboardInput;

    private boolean running = true;

    public MainMenu() {
        this.bank = new Bank();
        this.keyboardInput = new Scanner(System.in);
    }

    public void displayStartOptions() {
        System.out.println("\nWelcome to the 237 Bank App!");
        System.out.println("1. Log in");
        System.out.println("2. Create an account");
        System.out.println("3. Exit the app");
    }

    public void displayAccountOptions() {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Check balance");
        System.out.println("4. View transaction history");
        if (userAccount instanceof SavingsAccount) {
            System.out.println("5. Apply interest");
        } else {
            System.out.println("5. View overdraft status");
        }
        System.out.println("6. Take out a loan");
        System.out.println("7. Make a loan payment");
        System.out.println("8. Transfer money");
        System.out.println("9. Close account");
        System.out.println("10. Deposit in another currency");
        System.out.println("11. View balances in other currencies");
        System.out.println("12. Request money from another user");
        System.out.println("13. View pending payment requests");
        System.out.println("14. Log out");
        System.out.println("15. Exit the app");
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = keyboardInput.nextInt();
            keyboardInput.nextLine();
        }
        return selection;
    }

    public void processStartInput(int selection) {
        switch (selection) {
            case 1:
                performLogin();
                break;
            case 2:
                performCreateAccount();
                break;
            case 3:
                running = false;
                break;
        }
    }

    public void processAccountInput(int selection) {
        switch (selection) {
            case 1:
                performDeposit();
                break;
            case 2:
                performWithdrawal();
                break;
            case 3:
                System.out.printf("Your balance is: %.2f%n", userAccount.getBalance());
                System.out.printf("Outstanding loan: %.2f%n", userAccount.getLoanBalance());
                break;
            case 4:
                displayTransactionHistory();
                break;
            case 5:
                if (userAccount instanceof SavingsAccount) {
                    performApplyInterest();
                } else {
                    displayOverdraftStatus();
                }
                break;
            case 6:
                performTakeLoan();
                break;
            case 7:
                performLoanPayment();
                break;
            case 8:
                performTransfer();
                break;
            case 9:
                performCloseAccount();
                break;
            case 10:
                performForeignDeposit();
                break;
            case 11:
                displayForeignBalances();
                break;
            case 12:
                performSendPaymentRequest();
                break;
            case 13:
                performViewPendingRequests();
                break;
            case 14:
                userAccount = null;
                System.out.println("Logged out.");
                break;
            case 15:
                running = false;
                break;
        }
    }

    public void performCreateAccount() {
        System.out.println("What type of account would you like?");
        System.out.println("1. Checking (overdraft up to " + CHECKING_OVERDRAFT_LIMIT + ")");
        System.out.println("2. Savings (" + (SAVINGS_INTEREST_RATE * 100) + "% interest)");
        BankAccount account;
        if (getUserSelection(2) == 1) {
            account = new CheckingAccount(CHECKING_OVERDRAFT_LIMIT);
        } else {
            account = new SavingsAccount(SAVINGS_INTEREST_RATE);
        }
        bank.addAccount(account);

        String username = null;
        while (username == null) {
            System.out.print("Choose a username: ");
            String input = keyboardInput.nextLine();
            try {
                if (bank.createUsername(input, account)) {
                    username = input;
                } else {
                    System.out.println("That username is taken.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        boolean passwordSet = false;
        while (!passwordSet) {
            System.out.print("Choose a password (at least 8 characters): ");
            String password = keyboardInput.nextLine();
            try {
                bank.createPassword(username, password);
                passwordSet = true;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println("Account created! You can now log in.");
    }

    public void performLogin() {
        System.out.print("Username: ");
        String username = keyboardInput.nextLine();
        System.out.print("Password: ");
        String password = keyboardInput.nextLine();

        if (bank.login(username, password)) {
            if (bank.getAccount(username).isClosed()) {
                System.out.println("This account has been closed.");
                return;
            }
            currentUsername = username;
            userAccount = bank.getAccount(username);
            System.out.println("Login successful!");
        } else {
            System.out.println("Incorrect username or password.");
        }
    }

    public void performDeposit() {
        System.out.print("How much would you like to deposit: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            userAccount.deposit(amount);
            System.out.println("Deposit complete.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Invalid deposit amount.");
        }
    }

    public void performWithdrawal() {
        System.out.print("How much would you like to withdraw: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            double newBalance = userAccount.withdraw(amount);
            System.out.printf("Withdrawal complete. New balance: %.2f%n", newBalance);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performTakeLoan() {
        System.out.print("How much would you like to borrow: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            userAccount.takeLoan(amount);
            System.out.printf("Loan approved. Your balance is: %.2f%n", userAccount.getBalance());
            System.out.printf("Outstanding loan: %.2f%n", userAccount.getLoanBalance());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performLoanPayment() {
        System.out.print("How much would you like to pay toward your loan: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            double remainingLoan = userAccount.payLoan(amount);
            System.out.printf("Payment complete. Remaining loan: %.2f%n", remainingLoan);
            System.out.printf("Your balance is: %.2f%n", userAccount.getBalance());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performTransfer() {
        System.out.print("Username of the account to transfer to: ");
        String username = keyboardInput.nextLine();
        BankAccount destination = bank.getAccount(username);
        if (destination == null || destination.isClosed()) {
            System.out.println("No open account with that username.");
            return;
        }
        if (destination == userAccount) {
            System.out.println("You cannot transfer to your own account.");
            return;
        }

        System.out.print("How much would you like to transfer: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            userAccount.transferTo(destination, amount);
            System.out.printf("Transfer complete. New balance: %.2f%n", userAccount.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid transfer amount.");
        } catch (IllegalStateException e) {
            System.out.println("Insufficient funds for this transfer.");
        }
    }

    public void performCloseAccount() {
        System.out.print("Are you sure you want to close your account? (y/n): ");
        String answer = keyboardInput.nextLine();
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Account was not closed.");
            return;
        }

        try {
            userAccount.close();
            userAccount = null;
            System.out.println("Your account has been closed. You have been logged out.");
        } catch (IllegalStateException e) {
            System.out.println("Your account can only be closed with a 0 balance and no outstanding loan.");
            System.out.printf("Balance: %.2f%n", userAccount.getBalance());
            System.out.printf("Outstanding loan: %.2f%n", userAccount.getLoanBalance());
        }
    }

    public void displayTransactionHistory() {
        if (userAccount.getTransactionHistory().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction transaction : userAccount.getTransactionHistory()) {
            System.out.println(transaction.getTimestamp() + " " + transaction.getType() + " " + transaction.getSignedAmount(userAccount));
        }
    }

    public void performApplyInterest() {
        SavingsAccount savings = (SavingsAccount) userAccount;
        double interest = savings.applyInterest();
        System.out.printf("Applied %.2f in interest. New balance: %.2f%n", interest, savings.getBalance());
    }

    public void displayOverdraftStatus() {
        CheckingAccount checking = (CheckingAccount) userAccount;
        System.out.printf("Overdraft limit: %.2f%n", checking.getOverdraftLimit());
        System.out.printf("Available to withdraw: %.2f%n", checking.getBalance() + checking.getOverdraftLimit());
        if (checking.isOverdrawn()) {
            System.out.println("Your account is currently overdrawn.");
        }
    }

    public void performForeignDeposit() {
        System.out.println("Supported currencies: " + String.join(", ", CurrencyConverter.getSupportedCurrencies()));
        System.out.print("Currency code: ");
        String currency = keyboardInput.nextLine().trim();
        System.out.print("How much would you like to deposit: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            userAccount.depositForeign(currency, amount);
            System.out.println("Deposit complete.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void displayForeignBalances() {
        Map<String, Double> balances = userAccount.getForeignBalances();
        if (balances.isEmpty()) {
            System.out.println("You have no balances in other currencies.");
            return;
        }
        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            System.out.printf("%s: %.2f%n", entry.getKey(), entry.getValue());
        }

        System.out.print("Show conversions to dollars? (y/n): ");
        if (keyboardInput.nextLine().equalsIgnoreCase("y")) {
            for (Map.Entry<String, Double> entry : balances.entrySet()) {
                System.out.printf("%s: %.2f = $%.2f%n", entry.getKey(), entry.getValue(),
                        CurrencyConverter.toUsd(entry.getValue(), entry.getKey()));
            }
            System.out.printf("Total across all balances: $%.2f%n", userAccount.getTotalBalanceInUsd());
        }
    }

    public void performSendPaymentRequest() {
        System.out.print("Username of the person to request money from: ");
        String payerUsername = keyboardInput.nextLine();
        System.out.print("Amount to request: ");
        double amount = keyboardInput.nextDouble();
        keyboardInput.nextLine();

        try {
            bank.sendPaymentRequest(currentUsername, payerUsername, amount);
            System.out.println("Payment request sent.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performViewPendingRequests() {
        ArrayList<PaymentRequest> pending = bank.getPendingRequestsFor(currentUsername);
        if (pending.isEmpty()) {
            System.out.println("You have no pending payment requests.");
            return;
        }
        for (int i = 0; i < pending.size(); i++) {
            PaymentRequest request = pending.get(i);
            System.out.printf("%d. %s is requesting %.2f%n", i + 1, request.getRequesterUsername(), request.getAmount());
        }

        System.out.print("Enter a request number to respond to it, or 0 to go back: ");
        int choice = keyboardInput.nextInt();
        keyboardInput.nextLine();
        if (choice < 1 || choice > pending.size()) {
            return;
        }

        PaymentRequest chosen = pending.get(choice - 1);
        System.out.print("Accept (a) or decline (d)? ");
        String answer = keyboardInput.nextLine();
        try {
            if (answer.equalsIgnoreCase("a")) {
                bank.acceptRequest(chosen);
                System.out.printf("Payment sent. New balance: %.2f%n", userAccount.getBalance());
            } else if (answer.equalsIgnoreCase("d")) {
                bank.declineRequest(chosen);
                System.out.println("Request declined.");
            }
        } catch (IllegalStateException e) {
            System.out.println("Could not complete the payment (insufficient funds or the account is unavailable).");
        }
    }

    public void run() {
        while (running) {
            if (userAccount != null) {
                displayAccountOptions();
                processAccountInput(getUserSelection(ACCOUNT_OPTIONS));
            } else {
                displayStartOptions();
                processStartInput(getUserSelection(START_OPTIONS));
            }
        }
        System.out.println("Goodbye!");
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }
}
