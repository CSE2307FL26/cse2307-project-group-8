package main;

import java.util.*;

public class CustomerMenu {

    private static final int OPTIONS = 17;

    private MainMenu mainMenu;
    private Bank bank;
    private Scanner keyboardInput;
    private BankAccount userAccount;
    private String currentUsername;

    private boolean loggedIn = true;
    private boolean exitRequested = false;

    public CustomerMenu(MainMenu mainMenu, Bank bank, Scanner keyboardInput, String username) {
        this.mainMenu = mainMenu;
        this.bank = bank;
        this.keyboardInput = keyboardInput;
        this.currentUsername = username;
        this.userAccount = bank.getAccount(username);
    }

    public boolean run() {
        while (loggedIn) {
            displayOptions();
            processInput(mainMenu.getUserSelection(OPTIONS));
        }
        return exitRequested;
    }

    public void displayOptions() {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Check balance");
        System.out.println("4. View transaction history");
        System.out.println("5. " + (userAccount instanceof SavingsAccount ? "View interest rate" : "View overdraft status"));
        System.out.println("6. Take out a loan");
        System.out.println("7. Make a loan payment");
        System.out.println("8. Transfer money");
        System.out.println("9. Close account");
        System.out.println("10. Deposit in another currency");
        System.out.println("11. View balances in other currencies");
        System.out.println("12. Request money from another user");
        System.out.println("13. View pending payment requests");
        System.out.println("14. Share my account with someone");
        System.out.println("15. See what a loan would cost");
        System.out.println("16. Log out");
        System.out.println("17. Exit the app");
    }

    public void processInput(int selection) {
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
                    displayInterestRate();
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
                new JointAccountMenu(bank, keyboardInput, currentUsername).run();
                break;
            case 15:
                new LoanProjectionMenu(keyboardInput, userAccount).run();
                break;
            case 16:
                loggedIn = false;
                System.out.println("Logged out.");
                break;
            case 17:
                loggedIn = false;
                exitRequested = true;
                break;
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
        BankAccount destination = promptForTransferDestination();
        if (destination == null) {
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

    private BankAccount promptForTransferDestination() {
        System.out.print("Username of the account to transfer to: ");
        String username = keyboardInput.nextLine();
        BankAccount destination = bank.getAccount(username);
        if (destination == null || destination.isClosed()) {
            System.out.println("No open account with that username.");
            return null;
        }
        if (destination == userAccount) {
            System.out.println("You cannot transfer to your own account.");
            return null;
        }
        return destination;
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
            loggedIn = false;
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

    public void displayInterestRate() {
        SavingsAccount savings = (SavingsAccount) userAccount;
        System.out.println("Your interest rate is " + (savings.getInterestRate() * 100) + "%.");
        System.out.println("Interest is applied to your balance by the bank.");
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

        respondToRequest(pending.get(choice - 1));
    }

    private void respondToRequest(PaymentRequest request) {
        System.out.print("Accept (a) or decline (d)? ");
        String answer = keyboardInput.nextLine();
        try {
            if (answer.equalsIgnoreCase("a")) {
                bank.acceptRequest(request);
                System.out.printf("Payment sent. New balance: %.2f%n", userAccount.getBalance());
            } else if (answer.equalsIgnoreCase("d")) {
                bank.declineRequest(request);
                System.out.println("Request declined.");
            }
        } catch (IllegalStateException e) {
            System.out.println("Could not complete the payment (insufficient funds or the account is unavailable).");
        }
    }
}
